package baas.remittance.service.orchestration;

import baas.infra.core.CacheManagerAdapter;
import baas.remittance.config.RemittanceProperties;
import baas.remittance.entity.RemittanceStatus;
import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.repository.RemittanceTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class RemittanceStatusUpdater {
    Logger log = LoggerFactory.getLogger(RemittanceStatusUpdater.class);

    private final RemittanceTransactionRepository repo;
    private final CacheManagerAdapter cache;
    private final RemittanceProperties props;

    @Transactional
    public void advance(String txId, String clientTxId ,StepEvent event) {

        RemittanceTransaction tx = repo.findById(txId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + txId));
        RemittanceStatus prev = tx.getStatus();
        RemittanceStatus next = tx.getStatus().next(event);
        if (prev == next) {
            log.debug("duplicate status update for txId={} event={}", txId, event);
            return;
        }

        tx.updateStatus(next);
        repo.save(tx);

        log.info("[StatusUpdater][{}] {} → {} (trigger: {})", txId, prev.name(), next.name(), event.name());

        try {
            cache.put("orchestration:" + clientTxId, next.name(), props.getStatusCacheTtl().getSeconds());
            log.debug("[StatusUpdate][{}] Cached status: {} (ttl={}s)", clientTxId, next.name(), props.getStatusCacheTtl().getSeconds());
        } catch (Exception ex) {
            // Redis가 실패해도 DB 상태는 유지하도록. 운영 알람만 남김
            log.warn("[StatusUpdater][{}] Redis 캐시에 상태 저장 실패: {}", clientTxId, ex.getMessage(), ex);
        }
    }
}
