package baas.infra.redis;

import baas.infra.core.CacheManagerAdapter; //
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.RedisConnectionFailureException; // Redis 연결 실패 예외
import org.springframework.data.redis.core.RedisTemplate;
import java.util.concurrent.TimeUnit;

/**
 * Redis를 기반으로 하는 캐시 관리자 구현체입니다.
 * {@link CacheManagerAdapter} 인터페이스를 구현하여 Redis를 통한 캐시의 생성, 조회, 수정, 삭제(CRUD) 작업을 제공합니다.
 * 기본 캐시 만료 시간(timeout)은 생성자를 통해 주입받아 설정되며,
 * Redis 작업 중 예외 발생 시에는 관련 내용을 로깅한 후 해당 예외를 다시 호출 측으로 전파합니다.
 */
public class RedisCacheManager implements CacheManagerAdapter { //

    private static final Logger log = LoggerFactory.getLogger(RedisCacheManager.class); //
    private final RedisTemplate<String, Object> redisTemplate; //
    private final long defaultTimeoutSeconds; //

    /**
     * 새로운 RedisCacheManager 인스턴스를 생성합니다.
     * 외부에서 주입된 기본 캐시 만료 시간을 설정합니다.
     *
     * @param redisTemplate Redis 데이터 접근 및 조작을 위한 {@link RedisTemplate} 인스턴스
     * @param defaultTimeoutSeconds 기본 캐시 만료 시간 (초 단위).
     * 만약 0 이하의 값이 주입되면, 내부적으로 300초(5분)로 기본값이 설정됩니다.
     */
    public RedisCacheManager(RedisTemplate<String, Object> redisTemplate, long defaultTimeoutSeconds) {
        this.redisTemplate = redisTemplate; //
        this.defaultTimeoutSeconds = (defaultTimeoutSeconds <= 0) ? 300L : defaultTimeoutSeconds; //
    }

    /**
     * 지정된 키(key)와 값(value)으로 데이터를 Redis 캐시에 저장합니다.
     * 데이터는 지정된 타임아웃 시간(초 단위) 동안 캐시에 유효하게 유지됩니다.
     * 만약 {@code timeoutSeconds} 파라미터가 0 이하로 제공되면, 생성 시 설정된 {@code defaultTimeoutSeconds}가 적용됩니다.
     * Redis 작업 중 예외 발생 시에는 에러를 로깅하고 해당 예외를 다시 던집니다.
     *
     * @param key 캐시에 저장할 데이터의 고유 키
     * @param value 캐시에 저장할 데이터 객체
     * @param timeoutSeconds 데이터가 캐시에서 유지될 시간 (초 단위). 0 이하의 값이면 기본 타임아웃이 적용됩니다.
     * @param <T> 캐시에 저장될 값의 타입
     */
    @Override
    public <T> void put(String key, T value, long timeoutSeconds) {
        long effectiveTimeout = (timeoutSeconds <= 0) ? //
                this.defaultTimeoutSeconds : timeoutSeconds; //
        try {
            redisTemplate.opsForValue().set(key, value, effectiveTimeout, TimeUnit.SECONDS); //
        } catch (RedisConnectionFailureException e) { // NOSONAR
            log.error("Redis connection failed while putting key='{}': {}", key, e.getMessage()); //
            throw e; // 연결 실패는 명확히 전파
        } catch (Exception e) { // NOSONAR
            log.error("Failed to put key='{}' into Redis: {}", key, e.getMessage(), e); //
            throw e; // 그 외 예외도 전파
        }
    }

    /**
     * 지정된 키(key)와 값(value)으로 데이터를 Redis 캐시에 저장합니다.
     * 타임아웃은 "30s"(30초), "5m"(5분), "1h"(1시간)과 같은 문자열 형식으로 지정할 수 있습니다.
     * 이 메소드는 내부적으로 {@link #parseDuration(String)}을 호출하여 초 단위로 변환 후,
     * {@link #put(String, Object, long)} 메소드를 호출합니다.
     *
     * @param key 캐시에 저장할 데이터의 고유 키
     * @param value 캐시에 저장할 데이터 객체
     * @param timeoutWithUnit 데이터가 캐시에서 유지될 시간 (단위를 포함하는 문자열, 예: "30s", "5m", "1h").
     * 유효하지 않은 형식이거나 비어있는 문자열이 주어지면 기본 타임아웃이 적용됩니다.
     * @param <T> 캐시에 저장될 값의 타입
     */
    public <T> void put(String key, T value, String timeoutWithUnit) {
        long timeoutSeconds = parseDuration(timeoutWithUnit); //
        put(key, value, timeoutSeconds); //
    }

    /**
     * 시간 단위를 포함하는 문자열(예: "30s", "5m", "1h")을 입력받아 초(seconds) 단위의 long 값으로 파싱합니다.
     * 지원되는 단위는 's'(초), 'm'(분), 'h'(시간)이며, 대소문자를 구분하지 않습니다.
     * 단위가 없는 숫자 문자열은 초 단위로 간주합니다.
     * 입력된 문자열이 null이거나 비어있거나, 또는 파싱할 수 없는 형식인 경우,
     * 생성 시 설정된 {@code defaultTimeoutSeconds}를 반환합니다.
     *
     * @param timeoutWithUnit 파싱할 시간 단위 문자열
     * @return 파싱된 시간 (초 단위)
     */
    private long parseDuration(String timeoutWithUnit) {
        if (timeoutWithUnit == null || timeoutWithUnit.isBlank()) { //
            return this.defaultTimeoutSeconds; //
        }
        timeoutWithUnit = timeoutWithUnit.trim().toLowerCase(); //
        try {
            if (timeoutWithUnit.endsWith("s")) { //
                return Long.parseLong(timeoutWithUnit.substring(0, timeoutWithUnit.length() - 1)); //
            } else if (timeoutWithUnit.endsWith("m")) { //
                return Long.parseLong(timeoutWithUnit.substring(0, timeoutWithUnit.length() - 1)) * 60; //
            } else if (timeoutWithUnit.endsWith("h")) { //
                return Long.parseLong(timeoutWithUnit.substring(0, timeoutWithUnit.length() - 1)) * 3600; //
            } else { //
                // 아무 단위도 없으면 초로 처리
                return Long.parseLong(timeoutWithUnit); //
            }
        } catch (NumberFormatException e) { //
            log.warn("Could not parse timeout string '{}', using default {}s", timeoutWithUnit, this.defaultTimeoutSeconds, e); //
            return this.defaultTimeoutSeconds; //
        }
    }

    /**
     * 지정된 키(key)에 해당하는 데이터를 Redis 캐시에서 조회합니다.
     * 조회된 데이터는 지정된 클래스 타입({@code clazz})으로 캐스팅되어 반환됩니다.
     * Redis 작업 중 예외 발생 시에는 에러를 로깅하고 해당 예외를 다시 던집니다.
     *
     * @param key 캐시에서 조회할 데이터의 고유 키
     * @param clazz 반환될 데이터의 클래스 타입
     * @param <T> 반환될 값의 타입
     * @return 캐시에서 조회한 데이터 객체. 해당 키가 캐시에 없거나 만료된 경우 {@code null}을 반환할 수 있습니다.
     */
    @Override
    public <T> T get(String key, Class<T> clazz) {
        try {
            Object value = redisTemplate.opsForValue().get(key); //
            if (value == null) { //
                return null; //
            }
            return clazz.cast(value); //
        } catch (RedisConnectionFailureException e) { // NOSONAR
            log.error("Redis connection failed while getting key='{}': {}", key, e.getMessage()); //
            throw e; //
        } catch (Exception e) { // NOSONAR //
            log.error("Failed to get key='{}' from Redis: {}",key, e.getMessage(), e); //
            throw e; //
        }
    }

    /**
     * 지정된 키(key)에 해당하는 데이터를 Redis 캐시에서 삭제합니다.
     * Redis 작업 중 예외 발생 시에는 에러를 로깅하고 해당 예외를 다시 던집니다.
     *
     * @param key 캐시에서 삭제할 데이터의 고유 키
     */
    @Override
    public void delete(String key) {
        try {
            redisTemplate.delete(key); //
        } catch (RedisConnectionFailureException e) { // NOSONAR
            log.error("Redis connection failed while deleting key='{}': {}", key, e.getMessage()); //
            throw e; //
        } catch (Exception e) { // NOSONAR //
            log.error("Failed to delete key='{}' from Redis: {}", key, e.getMessage(), e); //
            throw e; //
        }
    }
}