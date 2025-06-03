package baas.remittance.service.cache;

import baas.infra.core.CacheManagerAdapter;
import baas.remittance.config.RemittanceProperties;
import baas.remittance.global.exception.RemittanceException;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class RemittanceCache {

    private static final String PREFIX = "orchestration:";
    private final CacheManagerAdapter cache;
    private final long ttlSeconds;

    public RemittanceCache(CacheManagerAdapter cache, RemittanceProperties props) {
        this.cache = cache;
        Duration ttl = props.getIdempotencyTtl();
        this.ttlSeconds = ttl != null ? ttl.getSeconds() : 600;
    }

    /** 멱등성 키 저장 */
    public void saveTx(String txId) {
        try {
            cache.put(PREFIX + txId, Boolean.TRUE, ttlSeconds);
        } catch (RuntimeException e) {
            throw new RemittanceException.CacheOperationException(e);
        }
    }

    /** 캐시 조회 */
    public boolean existsTx(String txId) {
        try {
            Boolean v = cache.get(PREFIX + txId, Boolean.class);
            return Boolean.TRUE.equals(v);
        } catch (RuntimeException e) {
            throw new RemittanceException.CacheOperationException(e);
        }
    }

    /** 성공·실패 후 캐시 제거 */
    public void delete(String txId) {
        try {
            cache.delete(PREFIX + txId);
        } catch (RuntimeException e) {
            throw new RemittanceException.CacheOperationException(e);
        }
    }
}
