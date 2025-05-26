package baas.remittance.cache;

import baas.infra.core.CacheManagerAdapter;
import baas.remittance.exception.RemittanceException.*;
import org.springframework.stereotype.Component;

@Component
public class RemittanceCache {

    private final CacheManagerAdapter cache;

    public RemittanceCache(CacheManagerAdapter cache) {
        this.cache = cache;
    }

    public void saveTx(String txId) {
        try {
            cache.put("tx:" + txId, Boolean.TRUE, 600);
        } catch (RuntimeException e) {
            throw new CacheOperationException(e);
        }
    }

    public boolean existsTx(String txId) {
        try {
            Boolean v = cache.get("tx:" + txId, Boolean.class);
            return Boolean.TRUE.equals(v);
        } catch (RuntimeException e) {
            throw new CacheOperationException(e);
        }
    }
}
