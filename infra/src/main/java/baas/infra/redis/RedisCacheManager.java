package baas.infra.redis;

import baas.infra.core.CacheManagerAdapter;
import org.springframework.data.redis.core.RedisTemplate;
import java.util.concurrent.TimeUnit;

public class RedisCacheManager implements CacheManagerAdapter {

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisCacheManager(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private static final long DEFAULT_TIMEOUT_SECONDS = 300;

    @Override
    public <T> void put(String key, T value, long timeoutSeconds) {
        if (timeoutSeconds <= 0) {
            timeoutSeconds = DEFAULT_TIMEOUT_SECONDS;
        }
        redisTemplate.opsForValue().set(key, value, timeoutSeconds, TimeUnit.SECONDS);
    }

    // (추가) 단위 붙은 문자열 파싱 버전
    public <T> void put(String key, T value, String timeoutWithUnit) {
        long timeoutSeconds = parseDuration(timeoutWithUnit);
        put(key, value, timeoutSeconds);
    }

    private long parseDuration(String timeoutWithUnit) {
        if (timeoutWithUnit == null || timeoutWithUnit.isBlank()) {
            return DEFAULT_TIMEOUT_SECONDS;
        }
        timeoutWithUnit = timeoutWithUnit.trim().toLowerCase();
        try {
            if (timeoutWithUnit.endsWith("s")) {
                return Long.parseLong(timeoutWithUnit.replace("s", ""));
            } else if (timeoutWithUnit.endsWith("m")) {
                return Long.parseLong(timeoutWithUnit.replace("m", "")) * 60;
            } else if (timeoutWithUnit.endsWith("h")) {
                return Long.parseLong(timeoutWithUnit.replace("h", "")) * 3600;
            } else {
                // 아무 단위도 없으면 초로 처리
                return Long.parseLong(timeoutWithUnit);
            }
        } catch (NumberFormatException e) {
            return DEFAULT_TIMEOUT_SECONDS;
        }
    }

    @Override
    public <T> T get(String key, Class<T> clazz) {
        Object value = redisTemplate.opsForValue().get(key);
        return clazz.cast(value);
    }

    @Override
    public void delete(String key) {
        redisTemplate.delete(key);
    }
}
