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
    public void advance(String txId, StepEvent event) {

        RemittanceTransaction tx = repo.findById(txId).orElseThrow();
        RemittanceStatus prev = tx.getStatus();
        RemittanceStatus next = tx.getStatus().next(event);
        if(prev == next){
            log.debug("duplicate status update for txId={} event={}", txId, event);
            return; // 중복 상태 업데이트 방지
        }
        tx.updateStatus(next);
        repo.save(tx);

        log.info(
                "[StatusUpdater][{}] {} → {} (trigger: {})",
                txId, prev.name(), next.name(), event.name()
        );

        cache.put(
                "orchestration:%s:status".formatted(txId),
                next.name(),
                props.getStatusCacheTtl().getSeconds());
                log.debug("[StatusUpdate][{}] Cached status: {} (ttl={}s",
                        txId, next.name(), props.getStatusCacheTtl().getSeconds());
    }
}
