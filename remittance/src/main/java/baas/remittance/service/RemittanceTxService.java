package baas.remittance.service;

import baas.infra.core.CacheManagerAdapter;
import baas.infra.core.EventPublisher;
import baas.remittance.service.command.RemittanceCommand;
import baas.remittance.service.event.RemittanceEvent;
import baas.remittance.entity.Currency;
import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.entity.RemittanceStatus;
import baas.remittance.repository.RemittanceTransactionRepository;
import baas.remittance.service.orchestration.RemittanceStatusUpdater;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class RemittanceTxService {

    private final EventPublisher<RemittanceEvent> eventPublisher; // KafkaEventPublisher 빈
    private final CacheManagerAdapter cache;                      // RedisCacheManager 빈
    private final RemittanceTransactionRepository repo;           // JPA
    private final RemittanceStatusUpdater statusUpdater;          // 상태 전이 헬퍼

    /** 송금 트랜잭션 시작 & 상태 이벤트 발행 */
    @Transactional
    public void remit(RemittanceCommand cmd) {

        /* 1. Idempotency – Redis 캐시 */
        String idKey = "orchestration:" + cmd.transactionId();
        if (Boolean.TRUE.equals(cache.get(idKey, Boolean.class))) {
            throw new IllegalStateException("Duplicate transactionId : " + cmd.transactionId());
        }
        cache.put(idKey, Boolean.TRUE, 600);   // 10 분 TTL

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

        /* 3. Kafka 이벤트 – Saga 최초 단계 */
        RemittanceEvent evt = new RemittanceEvent(
                cmd.transactionId(),
                "PENDING",
                cmd.sourceAccount(),
                cmd.targetAccount(),
                cmd.amount()
        );
        eventPublisher.publish("remittance.status", evt);
    }

    /** 출금 완료 콜백 → Kafka & Redis 상태 전이 */
    @Transactional
    public void markWithdrawn(String txId, BigDecimal amount) {
        statusUpdater.changeStatus(txId, RemittanceStatus.WITHDRAWN, "WITHDRAWN", amount);
    }

    /** 입금 완료 콜백 */
    @Transactional
    public void markDeposited(String txId, BigDecimal amount) {
        statusUpdater.changeStatus(txId, RemittanceStatus.DEPOSITED, "DEPOSITED", amount);
    }

    /** 실패 & 보상 */
    @Transactional
    public void markFailed(String txId, String reason) {
        RemittanceTransaction tx = repo.findById(txId).orElseThrow();
        tx.markAsFailed(reason);               // 도메인 메서드
        eventPublisher.publish("remittance.status",
                new RemittanceEvent(txId, "FAILED", tx.getFromAccountNumber(),
                        tx.getToAccountNumber(), tx.getAmount()));
        cache.delete("orchestration:" + txId);            // 실패 시 캐시 제거
    }
}
