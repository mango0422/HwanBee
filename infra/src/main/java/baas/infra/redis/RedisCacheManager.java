package baas.infra.redis;

import baas.infra.core.CacheManagerAdapter; // 캐시 관리 어댑터 인터페이스 import
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.RedisConnectionFailureException; // Redis 연결 실패 예외 import
import org.springframework.data.redis.core.RedisTemplate;
import java.util.concurrent.TimeUnit;

/**
 * Redis를 백엔드 저장소로 사용하는 {@link CacheManagerAdapter} 인터페이스의 구체적인 구현 클래스입니다.
 * 이 클래스는 Spring Data Redis의 {@link RedisTemplate}을 활용하여 Redis 서버와의 상호작용을 처리하며,
 * 캐시 데이터의 저장(put), 조회(get), 삭제(delete) 기능을 제공합니다.
 *
 * <p>주요 특징은 다음과 같습니다:</p>
 * <ul>
 * <li><strong>기본 만료 시간:</strong> 생성자를 통해 기본 캐시 만료 시간(초 단위)을 설정할 수 있으며,
 * 개별 {@code put} 작업 시 타임아웃을 명시하지 않으면 이 기본값이 사용됩니다.</li>
 * <li><strong>유연한 타임아웃 지정:</strong> {@code put} 메소드는 초 단위의 숫자형 타임아웃 외에도,
 * "30s" (30초), "5m" (5분), "1h" (1시간)과 같은 문자열 형식의 타임아웃도 지원합니다.</li>
 * <li><strong>예외 처리:</strong> Redis 작업 중 {@link RedisConnectionFailureException}과 같은 연결 실패 예외나
 * 기타 예외 발생 시, 관련 정보를 로깅하고 해당 예외를 호출 측으로 다시 전파하여
 * 상위 계층에서 적절히 대응할 수 있도록 합니다.</li>
 * </ul>
 *
 * @see CacheManagerAdapter
 * @see RedisTemplate
 * @see RedisConfig
 */
public class RedisCacheManager implements CacheManagerAdapter { // CacheManagerAdapter 인터페이스 구현

    private static final Logger log = LoggerFactory.getLogger(RedisCacheManager.class); // 로깅을 위한 SLF4J Logger
    private final RedisTemplate<String, Object> redisTemplate; // Redis 데이터 조작을 위한 RedisTemplate
    private final long defaultTimeoutSeconds; // 기본 캐시 만료 시간 (초 단위)

    /**
     * 새로운 {@code RedisCacheManager} 인스턴스를 생성합니다.
     * 이 생성자는 {@link RedisTemplate}과 기본 캐시 만료 시간을 주입받습니다.
     * 만약 주입된 {@code defaultTimeoutSeconds} 값이 0 이하일 경우, 내부적으로 300초(5분)를 기본 만료 시간으로 설정합니다.
     *
     * @param redisTemplate         Redis 데이터 접근 및 조작에 사용될 {@link RedisTemplate} 인스턴스.
     * 키는 {@code String}, 값은 {@code Object} 타입으로 구성되어야 합니다.
     * @param defaultTimeoutSeconds 캐시 항목에 대한 기본 만료 시간 (초 단위).
     * 개별 {@code put} 작업에서 타임아웃이 명시되지 않을 경우 이 값이 사용됩니다.
     * 0 이하의 값이 주어지면 5분(300초)으로 자동 설정됩니다.
     */
    public RedisCacheManager(RedisTemplate<String, Object> redisTemplate, long defaultTimeoutSeconds) {
        this.redisTemplate = redisTemplate;
        // 기본 타임아웃이 0 이하이면 300초(5분)로, 아니면 주어진 값으로 설정
        this.defaultTimeoutSeconds = (defaultTimeoutSeconds <= 0) ? 300L : defaultTimeoutSeconds;
        log.info("RedisCacheManager initialized with default timeout: {} seconds.", this.defaultTimeoutSeconds);
    }

    /**
     * 지정된 키(key)와 값(value)으로 데이터를 Redis 캐시에 저장하고, 지정된 시간(초 단위) 후에 만료되도록 설정합니다.
     * 만약 {@code timeoutSeconds} 파라미터가 0 이하로 제공되면, 이 클래스 생성 시 설정된
     * {@link #defaultTimeoutSeconds}가 만료 시간으로 적용됩니다.
     * Redis 서버와의 연결 실패 등 예외 발생 시, 에러 메시지를 로깅하고 해당 예외를 다시 발생시켜 호출 측에서 처리하도록 합니다.
     *
     * @param key            캐시에 저장할 데이터의 고유 키 ({@code String}).
     * @param value          캐시에 저장할 데이터 객체. 타입 {@code T}의 객체입니다.
     * @param timeoutSeconds 데이터가 캐시에서 유지될 시간 (초 단위). 0 이하의 값이면 기본 타임아웃이 적용됩니다.
     * @param <T>            캐시에 저장될 값의 타입.
     * @throws RedisConnectionFailureException Redis 서버 연결 실패 시 발생.
     * @throws RuntimeException 기타 Redis 작업 중 예외 발생 시 해당 예외를 그대로 전파.
     */
    @Override
    public <T> void put(String key, T value, long timeoutSeconds) {
        // 유효 타임아웃 결정: timeoutSeconds가 0 이하면 기본 타임아웃, 아니면 주어진 타임아웃 사용
        long effectiveTimeout = (timeoutSeconds <= 0) ?
                this.defaultTimeoutSeconds : timeoutSeconds;
        try {
            // RedisTemplate을 사용하여 key-value 쌍을 저장하고 만료 시간 설정
            redisTemplate.opsForValue().set(key, value, effectiveTimeout, TimeUnit.SECONDS);
            if (log.isDebugEnabled()) {
                log.debug("Put data into Redis. Key: '{}', Timeout: {}s", key, effectiveTimeout);
            }
        } catch (RedisConnectionFailureException e) { // Redis 연결 실패 예외 처리 (SonarLint 지적 회피를 위해 NOSONAR 주석 제거 가능)
            log.error("Redis connection failed while putting key='{}': {}", key, e.getMessage(), e); // 상세 로깅 추가
            throw e; // 연결 실패는 명확히 전파
        } catch (Exception e) { // 그 외 Redis 작업 중 예외 처리 (SonarLint 지적 회피를 위해 NOSONAR 주석 제거 가능)
            log.error("Failed to put key='{}' into Redis: {}", key, e.getMessage(), e);
            throw e; // 그 외 예외도 전파
        }
    }

    /**
     * 지정된 키(key)와 값(value)으로 데이터를 Redis 캐시에 저장합니다.
     * 타임아웃은 "30s"(30초), "5m"(5분), "1h"(1시간)과 같은 문자열 형식으로 유연하게 지정할 수 있습니다.
     * 이 메소드는 내부적으로 {@link #parseDuration(String)}을 호출하여 문자열 형식의 타임아웃을 초 단위로 변환한 후,
     * {@link #put(String, Object, long)} 메소드를 호출하여 실제 캐시 저장을 수행합니다.
     * 유효하지 않은 타임아웃 문자열이 주어지거나 문자열이 비어있는 경우, 기본 타임아웃({@link #defaultTimeoutSeconds})이 적용됩니다.
     *
     * @param key             캐시에 저장할 데이터의 고유 키 ({@code String}).
     * @param value           캐시에 저장할 데이터 객체. 타입 {@code T}의 객체입니다.
     * @param timeoutWithUnit 데이터가 캐시에서 유지될 시간. 단위를 포함하는 문자열 (예: "30s", "5m", "1h", "60").
     * 단위가 없는 숫자는 초로 간주됩니다. null 또는 빈 문자열, 혹은 파싱 불가능한 형식일 경우 기본 타임아웃이 적용됩니다.
     * @param <T>             캐시에 저장될 값의 타입.
     * @see #parseDuration(String)
     * @see #put(String, Object, long)
     */
    public <T> void put(String key, T value, String timeoutWithUnit) {
        long timeoutSeconds = parseDuration(timeoutWithUnit); // 문자열 타임아웃을 초 단위로 변환
        put(key, value, timeoutSeconds); // 변환된 초 단위 타임아웃으로 put 메소드 호출
    }

    /**
     * 시간 단위를 포함하는 문자열(예: "30s", "5m", "1h", 또는 단순 숫자 "60")을 입력받아
     * 초(seconds) 단위의 {@code long} 값으로 파싱합니다.
     * <p>지원되는 단위는 다음과 같습니다 (대소문자 구분 안 함):</p>
     * <ul>
     * <li>'s': 초 (seconds)</li>
     * <li>'m': 분 (minutes)</li>
     * <li>'h': 시간 (hours)</li>
     * </ul>
     * <p>만약 입력된 문자열에 단위가 명시되어 있지 않으면 (예: "60"), 해당 숫자는 초 단위로 간주됩니다.</p>
     * <p>입력된 문자열이 {@code null}이거나, 비어있거나(blank), 또는 지원되지 않는 형식이거나 숫자 변환에 실패하는 경우,
     * 이 클래스 생성 시 설정된 {@link #defaultTimeoutSeconds} 값을 반환하며 경고 로그를 남깁니다.</p>
     *
     * @param timeoutWithUnit 파싱할 시간 단위 문자열 (예: "30s", "5m", "1h", "60").
     * @return 파싱된 시간 (초 단위 {@code long}). 파싱 실패 시 기본 타임아웃 값을 반환합니다.
     */
    private long parseDuration(String timeoutWithUnit) {
        if (timeoutWithUnit == null || timeoutWithUnit.isBlank()) { // 입력 문자열이 null이거나 공백이면
            log.warn("Timeout string is null or blank, using default timeout: {}s", this.defaultTimeoutSeconds);
            return this.defaultTimeoutSeconds; // 기본 타임아웃 반환
        }
        String trimmedTimeout = timeoutWithUnit.trim().toLowerCase(); // 양쪽 공백 제거 및 소문자로 변환
        try {
            if (trimmedTimeout.endsWith("s")) { // 's'로 끝나면 초 단위
                return Long.parseLong(trimmedTimeout.substring(0, trimmedTimeout.length() - 1));
            } else if (trimmedTimeout.endsWith("m")) { // 'm'으로 끝나면 분 단위 (초로 변환)
                return Long.parseLong(trimmedTimeout.substring(0, trimmedTimeout.length() - 1)) * 60;
            } else if (trimmedTimeout.endsWith("h")) { // 'h'으로 끝나면 시간 단위 (초로 변환)
                return Long.parseLong(trimmedTimeout.substring(0, trimmedTimeout.length() - 1)) * 3600;
            } else { // 단위가 없으면 숫자로만 간주하여 초 단위로 처리
                return Long.parseLong(trimmedTimeout);
            }
        } catch (NumberFormatException e) { // 숫자 변환 실패 시
            log.warn("Could not parse timeout string '{}'. Invalid number format. Using default timeout: {}s", timeoutWithUnit, this.defaultTimeoutSeconds, e);
            return this.defaultTimeoutSeconds; // 기본 타임아웃 반환
        }
    }

    /**
     * 지정된 키(key)에 해당하는 데이터를 Redis 캐시에서 조회합니다.
     * 조회된 데이터는 {@link RedisTemplate}에 설정된 역직렬화기를 통해 객체로 변환된 후,
     * 명시된 {@code clazz} 타입으로 안전하게 캐스팅되어 반환됩니다.
     * 만약 해당 키가 캐시에 존재하지 않거나 이미 만료된 경우 {@code null}을 반환합니다.
     * Redis 서버와의 연결 실패 등 예외 발생 시, 에러 메시지를 로깅하고 해당 예외를 다시 발생시켜 호출 측에서 처리하도록 합니다.
     *
     * @param key   캐시에서 조회할 데이터의 고유 키 ({@code String}).
     * @param clazz 반환될 데이터의 기대 클래스 타입 ({@code Class<T>}). 이 타입으로 캐스팅됩니다.
     * @param <T>   반환될 값의 타입.
     * @return 캐시에서 조회한 데이터 객체. 키가 없거나 만료된 경우 {@code null}을 반환.
     * 타입 캐스팅이 실패할 경우 {@link ClassCastException}이 발생할 수 있습니다 (이는 일반적으로 잘못된 {@code clazz} 제공 시 발생).
     * @throws RedisConnectionFailureException Redis 서버 연결 실패 시 발생.
     * @throws RuntimeException 기타 Redis 작업 중 예외 발생 시 해당 예외를 그대로 전파.
     */
    @Override
    public <T> T get(String key, Class<T> clazz) {
        try {
            Object value = redisTemplate.opsForValue().get(key); // Redis에서 키에 해당하는 값 조회
            if (value == null) { // 값이 없으면 (키가 없거나 만료됨)
                if (log.isTraceEnabled()) { // TRACE 레벨 로깅으로 변경 (조회 실패는 흔할 수 있으므로)
                    log.trace("Cache miss for key: '{}'", key);
                }
                return null; // null 반환
            }
            if (log.isDebugEnabled()) {
                log.debug("Retrieved data from Redis. Key: '{}', Type: {}", key, value.getClass().getName());
            }
            // 조회된 값을 명시된 클래스 타입으로 캐스팅하여 반환
            // clazz.cast()는 타입 안전성을 보장하며, 호환되지 않으면 ClassCastException 발생
            return clazz.cast(value);
        } catch (RedisConnectionFailureException e) { // Redis 연결 실패 예외 처리 (SonarLint 지적 회피를 위해 NOSONAR 주석 제거 가능)
            log.error("Redis connection failed while getting key='{}': {}", key, e.getMessage(), e);
            throw e;
        } catch (ClassCastException e) { // 타입 캐스팅 실패 예외 처리
            log.error("Failed to cast value for key='{}' to type '{}'. Actual type: '{}'. Error: {}",
                    key, clazz.getName(), (redisTemplate.opsForValue().get(key) != null ? redisTemplate.opsForValue().get(key).getClass().getName() : "null"), e.getMessage(), e);
            throw e; // 캐스팅 예외도 전파
        }
        catch (Exception e) { // 그 외 Redis 작업 중 예외 처리 (SonarLint 지적 회피를 위해 NOSONAR 주석 제거 가능)
            log.error("Failed to get key='{}' from Redis: {}",key, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 지정된 키(key)에 해당하는 데이터를 Redis 캐시에서 삭제합니다.
     * 만약 해당 키가 캐시에 존재하지 않으면 아무런 동작도 수행하지 않습니다 (오류 발생 안 함).
     * Redis 서버와의 연결 실패 등 예외 발생 시, 에러 메시지를 로깅하고 해당 예외를 다시 발생시켜 호출 측에서 처리하도록 합니다.
     *
     * @param key 캐시에서 삭제할 데이터의 고유 키 ({@code String}).
     * @throws RedisConnectionFailureException Redis 서버 연결 실패 시 발생.
     * @throws RuntimeException 기타 Redis 작업 중 예외 발생 시 해당 예외를 그대로 전파.
     */
    @Override
    public void delete(String key) {
        try {
            Boolean deleted = redisTemplate.delete(key); // Redis에서 키 삭제 시도
            if (log.isDebugEnabled()) {
                if (Boolean.TRUE.equals(deleted)) {
                    log.debug("Deleted data from Redis. Key: '{}'", key);
                } else {
                    log.debug("Attempted to delete key '{}' from Redis, but key was not found or not deleted.", key);
                }
            }
        } catch (RedisConnectionFailureException e) { // Redis 연결 실패 예외 처리 (SonarLint 지적 회피를 위해 NOSONAR 주석 제거 가능)
            log.error("Redis connection failed while deleting key='{}': {}", key, e.getMessage(), e);
            throw e;
        } catch (Exception e) { // 그 외 Redis 작업 중 예외 처리 (SonarLint 지적 회피를 위해 NOSONAR 주석 제거 가능)
            log.error("Failed to delete key='{}' from Redis: {}", key, e.getMessage(), e);
            throw e;
        }
    }
}