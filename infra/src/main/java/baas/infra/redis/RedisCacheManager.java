package baas.infra.redis;

import baas.infra.core.CacheManagerAdapter;
import org.springframework.data.redis.core.RedisTemplate;
import java.util.concurrent.TimeUnit;

/**
 * Redis를 기반으로 하는 캐시 관리자 구현체.
 * {@link CacheManagerAdapter} 인터페이스를 구현하여 Redis를 통한 캐시 CRUD 작업을 제공합니다.
 */
public class RedisCacheManager implements CacheManagerAdapter {

    private final RedisTemplate<String, Object> redisTemplate;

    /** 기본 캐시 타임아웃 시간 (초). */
    private static final long DEFAULT_TIMEOUT_SECONDS = 300; // 5분

    /**
     * 새로운 RedisCacheManager 인스턴스를 생성합니다.
     *
     * @param redisTemplate Redis 작업을 수행하기 위한 {@link RedisTemplate}
     */
    public RedisCacheManager(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 지정된 키와 값으로 데이터를 Redis 캐시에 저장합니다.
     * 지정된 타임아웃 시간(초) 동안 데이터가 유효합니다.
     * 타임아웃이 0 이하일 경우 {@link #DEFAULT_TIMEOUT_SECONDS}가 적용됩니다.
     *
     * @param key 캐시에 저장할 데이터의 키
     * @param value 캐시에 저장할 데이터 객체
     * @param timeoutSeconds 데이터가 캐시에서 유지될 시간 (초 단위). 0 이하의 값이면 기본 타임아웃이 적용됩니다.
     * @param <T> 값의 타입
     */
    @Override
    public <T> void put(String key, T value, long timeoutSeconds) {
        if (timeoutSeconds <= 0) {
            timeoutSeconds = DEFAULT_TIMEOUT_SECONDS;
        }
        redisTemplate.opsForValue().set(key, value, timeoutSeconds, TimeUnit.SECONDS);
    }

    /**
     * (추가) 지정된 키와 값으로 데이터를 Redis 캐시에 저장합니다.
     * 타임아웃은 "30s", "5m", "1h"와 같은 문자열 형식으로 지정할 수 있습니다.
     *
     * @param key 캐시에 저장할 데이터의 키
     * @param value 캐시에 저장할 데이터 객체
     * @param timeoutWithUnit 데이터가 캐시에서 유지될 시간 (단위 포함 문자열, 예: "30s", "5m", "1h").
     * 유효하지 않은 형식이거나 비어있으면 기본 타임아웃이 적용됩니다.
     * @param <T> 값의 타입
     */
    public <T> void put(String key, T value, String timeoutWithUnit) {
        long timeoutSeconds = parseDuration(timeoutWithUnit);
        put(key, value, timeoutSeconds);
    }

    /**
     * 문자열 형태의 시간 단위를 초(seconds)로 파싱합니다.
     * "30s", "5m", "1h" 등의 형식을 지원합니다. 단위가 없으면 초로 간주합니다.
     * 파싱 실패 시 {@link #DEFAULT_TIMEOUT_SECONDS}를 반환합니다.
     *
     * @param timeoutWithUnit 파싱할 시간 단위 문자열
     * @return 파싱된 시간 (초 단위)
     */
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

    /**
     * 지정된 키에 해당하는 데이터를 Redis 캐시에서 가져옵니다.
     *
     * @param key 캐시에서 가져올 데이터의 키
     * @param clazz 반환될 데이터의 클래스 타입
     * @param <T> 값의 타입
     * @return 캐시에서 가져온 데이터 객체. 해당 키가 없거나 만료된 경우 null을 반환할 수 있습니다.
     */
    @Override
    public <T> T get(String key, Class<T> clazz) {
        Object value = redisTemplate.opsForValue().get(key);
        return clazz.cast(value);
    }

    /**
     * 지정된 키에 해당하는 데이터를 Redis 캐시에서 삭제합니다.
     *
     * @param key 캐시에서 삭제할 데이터의 키
     */
    @Override
    public void delete(String key) {
        redisTemplate.delete(key);
    }
}