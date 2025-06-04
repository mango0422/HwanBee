package baas.remittance.service.cache;

import baas.infra.core.CacheManagerAdapter;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

@Component
public class RemittanceCache {
    Logger log = LoggerFactory.getLogger(RemittanceCache.class);

    private final CacheManagerAdapter cache;
    private final Counter redisErrorCounter;
    private final AtomicInteger redisFallbackCount = new AtomicInteger(0);
    private final Gauge redisFallbackGauge;
    private static final String IDEMPOTENCY_PREFIX = "orchestration:";

    public RemittanceCache(CacheManagerAdapter cache, MeterRegistry meterRegistry) {
        this.cache = cache;
        this.redisErrorCounter = meterRegistry.counter("remittance.redis.error.count");
        this.redisFallbackGauge = Gauge.builder(
                        "remittance.redis.fallback.instances",
                        redisFallbackCount,      // AtomicInteger 인스턴스
                        AtomicInteger::get       // 값을 읽어 올 getter
                )
                .description("Redis fallback 발생 인스턴스 수")
                .register(meterRegistry);
    }

    /** 멱등성 키 저장 */
    @Retryable(
            retryFor = { RedisConnectionFailureException.class },
            maxAttempts = 2,
            backoff = @Backoff(delay = 200)
    )
    public void saveTx(String txId, long ttlSeconds) {
        try {
            cache.put(IDEMPOTENCY_PREFIX + txId, Boolean.TRUE, ttlSeconds);
        } catch (RedisConnectionFailureException ex) {
            redisErrorCounter.increment();
            redisFallbackCount.incrementAndGet();
            log.warn("[Redis][멱등성 저장 실패] txId={} - Redis 연결 문제: {}", txId, ex.getMessage());
        } catch (Exception ex) {
            redisErrorCounter.increment();
            redisFallbackCount.incrementAndGet();
            log.error("[Redis][멱등성 저장 예외] txId={} - 예외 발생: {}", txId, ex.getMessage(), ex);
        }
    }

    /** 캐시 조회 */
    public boolean existsTx(String txId) {
        try {
            Boolean v = cache.get("orchestration:" + txId, Boolean.class);
            return Boolean.TRUE.equals(v);
        } catch (RedisConnectionFailureException ex) {
            redisErrorCounter.increment();
            redisFallbackCount.incrementAndGet();
            log.warn("[Redis][멱등성 체크 실패] txId={} - Redis 연결 문제: {}", txId, ex.getMessage());
            // Kibana Alert를 위해 로그 수준 WARN 유지
            return false; // fallback
        } catch (Exception ex) {
            redisErrorCounter.increment();
            redisFallbackCount.incrementAndGet();
            log.error("[Redis][멱등성 체크 예외] txId={} - 예외 발생: {}", txId, ex.getMessage(), ex);
            return false;
        }
    }

    /** 성공·실패 후 캐시 제거 */
    public void delete(String txId) {
        safe(() -> { cache.delete(IDEMPOTENCY_PREFIX + txId); return null; }, null);
    }

    private <T> T safe(Supplier<T> fn, T fallback) {
        try { return fn.get(); }
        catch (RuntimeException e) {
            log.warn("[Redis] connectivity issue: {}", e.getMessage());
            redisFallbackCount.incrementAndGet();
            return fallback;      // 멱등 캐시 못 써도 서비스 계속
        }
    }

    @Recover
    public void recoverSaveTx(RedisConnectionFailureException ex, String txId) {
        redisErrorCounter.increment();
        redisFallbackCount.incrementAndGet();
        log.warn("[Redis][멱등성 저장 재시도 실패] txId={} - 최종 fallback: {}", txId, ex.getMessage());
    }
}
