package baas.remittance.service;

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

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class RemittanceTxService {

    private final EventPublisher<RemittanceEvent> eventPublisher; // KafkaEventPublisher 빈
    private final RemittanceCache remittanceCache;                // Redis 캐시
    private final RemittanceTransactionRepository repo;           // JPA
    private final RemittanceStatusUpdater statusUpdater;          // 상태 전이 헬퍼

    /** 송금 트랜잭션 시작 & 상태 이벤트 발행 */
    @Transactional
    public void remit(RemittanceCommand cmd) {
        /* 1. Idempotency – Redis 캐시 */
        if (remittanceCache.existsTx(cmd.transactionId())) {
            throw new IllegalStateException("Duplicate transactionId : " + cmd.transactionId());
        }
        remittanceCache.saveTx(cmd.transactionId());

        /* 2. DB 스냅숏 (immutable 필드만) */
        RemittanceTransaction tx = RemittanceTransaction.builder()
                .transactionId(cmd.transactionId())
                .fromAccountNumber(cmd.sourceAccount())
                .toAccountNumber(cmd.targetAccount())
                .amount(cmd.amount())
                .currency(Currency.valueOf(cmd.currency()))
                .description(cmd.description())
                .status(RemittanceStatus.PENDING)
                .build();
        repo.save(tx);                         // INSERT 1회만 수행

        /* 3. Kafka 이벤트 발행 */
        eventPublisher.publish("remittance.status",
                new RemittanceEvent(cmd.transactionId(), RemittanceStatus.PENDING.name(),
                        cmd.sourceAccount(), cmd.targetAccount(), cmd.amount()));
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
