package baas.remittance.service.orchestration;

import baas.infra.core.CacheManagerAdapter;
import baas.infra.core.EventPublisher;
import baas.remittance.service.event.RemittanceEvent;
import baas.remittance.entity.RemittanceStatus;
import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.repository.RemittanceTransactionRepository;
import baas.remittance.service.RemittanceService;
import baas.remittance.service.event.RemittanceLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class RemittanceStatusUpdater {

    private final CacheManagerAdapter cache;
    private final EventPublisher<RemittanceEvent> publisher;
    private final RemittanceTransactionRepository repo;
    private final RemittanceService remittanceService;

    public void changeStatus(String txId, RemittanceStatus next, String stepName, BigDecimal amount) {
        RemittanceTransaction tx = repo.findById(txId).orElseThrow();
        switch (next) {
            case WITHDRAWN -> tx.updateWithdrawal("wd-" + txId);
            case DEPOSITED -> tx.updateDeposit("dp-" + txId);
            default -> throw new IllegalArgumentException("Unsupported Status");
        }
        cache.put("orchestration:" + txId + ":status", next.name(), 600);
        publisher.publish("remittance.status",
                new RemittanceEvent(txId, stepName, tx.getFromAccountNumber(), tx.getToAccountNumber(), amount));
    }

    public void markWithdrawn(String txId, BigDecimal amount) {
        remittanceService.updateWithdrawalInfo(txId, "wd-" + txId);
        // Redis 상태 저장
        cache.put("orchestration:" + txId + ":status", RemittanceStatus.WITHDRAWN.name(), 600);
        // Kafka 이벤트 발행
        publisher.publish("remittance.status", new RemittanceEvent(txId, "WITHDRAWN", null, null, amount));
    }
}
