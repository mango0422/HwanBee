package baas.remittance.service.cache;

import baas.infra.core.CacheManagerAdapter;
import baas.remittance.global.exception.RemittanceException;
import org.springframework.stereotype.Component;

@Component
public class RemittanceCache {

    private final CacheManagerAdapter cache;

    public RemittanceCache(CacheManagerAdapter cache) {
        this.cache = cache;
    }

    public void saveTx(String txId) {
        try {
            cache.put("orchestration:" + txId, Boolean.TRUE, 600);
        } catch (RuntimeException e) {
            throw new RemittanceException.CacheOperationException(e);
        }
    }

    public boolean existsTx(String txId) {
        try {
            Boolean v = cache.get("orchestration:" + txId, Boolean.class);
            return Boolean.TRUE.equals(v);
        } catch (RuntimeException e) {
            throw new RemittanceException.CacheOperationException(e);
        }
    }
}
