package baas.remittance.service;

import baas.remittance.config.RemittanceProperties;
import baas.remittance.global.exception.RemittanceException;
import baas.remittance.service.cache.RemittanceCache;
import baas.infra.core.EventPublisher;
import baas.remittance.service.command.RemittanceCommand;
import baas.remittance.service.event.RemittanceEvent;
import baas.remittance.entity.Currency;
import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.entity.RemittanceStatus;
import baas.remittance.repository.RemittanceTransactionRepository;
import baas.remittance.service.orchestration.RemittanceStatusUpdater;
import baas.remittance.service.orchestration.StepEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RemittanceTxService {

    private final EventPublisher<RemittanceEvent> eventPublisher; // KafkaEventPublisher 빈
    private final RemittanceCache remittanceCache;                // Redis 캐시
    private final RemittanceTransactionRepository repo;           // JPA
    private final RemittanceStatusUpdater statusUpdater;          // 상태 전이 헬퍼
    private final RemittanceProperties props;                     // TTL 값을 불러오기 위해 추가

    /** 송금 트랜잭션 시작 & 상태 이벤트 발행 */
    @Transactional(transactionManager = "remitChainedTx")
    public void  remit(RemittanceCommand cmd) {
        /* 1. Idempotency – Redis 캐시 */
        if (remittanceCache.existsTx(cmd.clientTransactionId())) {
            throw new RemittanceException.DuplicateTransactionException();
        }
        // TTL을 props에서 가져온 뒤, saveTx 호출
        remittanceCache.saveTx(cmd.clientTransactionId(), props.getIdempotencyTtl().getSeconds());

        /* 2. DB 저장 (status=PENDING) */
        RemittanceTransaction tx = RemittanceTransaction.builder()
                .transactionId(cmd.transactionId())
                .fromAccountNumber(cmd.fromAccountNumber())
                .toAccountNumber(cmd.toAccountNumber())
                .amount(cmd.amount())
                .currency(Currency.valueOf(cmd.currency()))
                .description(cmd.description())
                .status(RemittanceStatus.PENDING)
                .build();
        repo.save(tx);

        /* 3. Kafka 이벤트 발행 */
        eventPublisher.publish("remittance.status",
                new RemittanceEvent(
                        cmd.transactionId(),
                        RemittanceStatus.PENDING.name(),
                        cmd.fromAccountNumber(),
                        cmd.toAccountNumber(),
                        cmd.amount()
                ));
    }

    /** 출금 완료 콜백 → Kafka & Redis 상태 전이 */
    @Transactional
    public void markWithdrawn(String txId) {
        statusUpdater.advance(txId, StepEvent.WITHDRAW_SUCCESS);

        RemittanceTransaction tx = repo.findById(txId).orElseThrow();
        eventPublisher.publish(
                "remittance.status",
                new RemittanceEvent(
                        txId,
                        RemittanceStatus.WITHDRAWN.name(),
                        tx.getFromAccountNumber(),
                        tx.getToAccountNumber(),
                        tx.getAmount()
                )
        );
    }

    @Transactional
    public void markWithdrawProcessing(String txId) {
        statusUpdater.advance(txId, StepEvent.WITHDRAW_STARTED);

        RemittanceTransaction tx = repo.findById(txId).orElseThrow();
        eventPublisher.publish("remittance.status",
                new RemittanceEvent(txId,
                        RemittanceStatus.WITHDRAWAL_PROCESSING.name(),
                        tx.getFromAccountNumber(),
                        tx.getToAccountNumber(),
                        tx.getAmount()));
    }

    /** 입금 완료 콜백 */
    @Transactional
    public void markDeposited(String txId) {
        statusUpdater.advance(txId, StepEvent.DEPOSIT_SUCCESS);
        remittanceCache.delete(txId); // Redis 캐시에서 삭제

        RemittanceTransaction tx = repo.findById(txId).orElseThrow();
        eventPublisher.publish(
                "remittance.status",
                new RemittanceEvent(
                        txId,
                        RemittanceStatus.DEPOSITED.name(),
                        tx.getFromAccountNumber(),
                        tx.getToAccountNumber(),
                        tx.getAmount()
                )
        );
    }

    @Transactional
    public void markDepositProcessing(String txId) {
        statusUpdater.advance(txId, StepEvent.DEPOSIT_STARTED);

        RemittanceTransaction tx = repo.findById(txId).orElseThrow();
        eventPublisher.publish("remittance.status",
                new RemittanceEvent(txId,
                        RemittanceStatus.DEPOSIT_PROCESSING.name(),
                        tx.getFromAccountNumber(),
                        tx.getToAccountNumber(),
                        tx.getAmount()));
    }

    /** 실패 & 보상 */
    @Transactional
    public void markFailed(String txId, String reason) {
        RemittanceTransaction tx = repo.findById(txId).orElseThrow();
        tx.markAsFailed(reason);

        eventPublisher.publish(
                "remittance.status",
                new RemittanceEvent(
                        txId,
                        RemittanceStatus.FAILED.name(),
                        tx.getFromAccountNumber(),
                        tx.getToAccountNumber(),
                        tx.getAmount()
                )
        );

        remittanceCache.delete(txId); // Redis 캐시에서 삭제
    }
}
