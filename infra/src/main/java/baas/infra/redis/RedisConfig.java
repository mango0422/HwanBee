package baas.infra.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;  // 외부 설정값 주입을 위해 추가
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory; 
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;  // 키 직렬화기 명시를 위해 추가

/**
 * Redis 관련 핵심 구성요소를 설정하고 Spring Bean으로 등록하는 {@code @Configuration} 클래스입니다.
 * 이 클래스는 애플리케이션에서 Redis를 캐시 저장소 또는 메시지 브로커 등으로 활용하기 위한
 * 기반 설정을 제공합니다.
 *
 * <p>주요 빈 구성:</p>
 * <ul>
 * <li>{@link RedisTemplate}: Redis 서버와 상호작용하기 위한 중심 클래스입니다.
 * 이 설정에서는 키(key)는 {@link StringRedisSerializer}를 사용하여 문자열로 직렬화하고,
 * 값(value)은 {@link GenericJackson2JsonRedisSerializer}를 사용하여 Java 객체를 JSON 형식으로 직렬화 및 역직렬화하도록 구성합니다.
 * 해시(Hash) 데이터 타입의 키와 값에 대해서도 동일한 직렬화 방식을 적용하여 일관성을 유지합니다.
 * 이러한 설정은 다양한 타입의 객체를 Redis에 저장하고 조회할 때 유용합니다.
 * </li>
 * <li>{@link RedisCacheManager}: {@link baas.infra.core.CacheManagerAdapter}의 Redis 기반 구현체입니다.
 * 이 캐시 관리자는 위에서 구성된 {@link RedisTemplate}을 사용하며,
 * 캐시 항목의 기본 만료 시간은 외부 프로퍼티 파일(예: {@code application.properties} 또는 {@code application.yml})에서
 * {@code infra.redis.default-cache-timeout-seconds} 키를 통해 주입받아 설정됩니다.
 * 만약 해당 프로퍼티가 설정되어 있지 않으면 기본값으로 300초(5분)가 사용됩니다.
 * </li>
 * </ul>
 *
 * @see RedisTemplate
 * @see RedisCacheManager
 * @see StringRedisSerializer
 * @see GenericJackson2JsonRedisSerializer
 * @see RedisConnectionFactory
 */
@Configuration 
public class RedisConfig {

    /**
     * Redis 캐시 항목에 대한 기본 만료 시간 (초 단위)입니다.
     * 이 값은 {@code application.properties} 또는 {@code application.yml}과 같은 외부 설정 파일에서
     * {@code infra.redis.default-cache-timeout-seconds} 프로퍼티 키를 통해 주입받습니다.
     * 해당 프로퍼티가 설정되어 있지 않은 경우, 기본값으로 300초(5분)가 사용됩니다. 
     */
    @Value("${infra.redis.default-cache-timeout-seconds:300}") 
    private long defaultCacheTimeoutSeconds;

    /**
     * JSON 직렬화 및 역직렬화를 위해 사용되는 Jackson {@link ObjectMapper}입니다.
     * 이 ObjectMapper는 {@link GenericJackson2JsonRedisSerializer}를 구성하는 데 사용되어,
     * Redis에 저장되는 값(value)을 JSON 형식으로 변환하고, Redis에서 읽어온 JSON을
     * Java 객체로 변환하는 역할을 합니다. Spring Boot에 의해 자동 구성되거나
     * 사용자 정의된 ObjectMapper 인스턴스가 주입될 수 있습니다.
     */
    private final ObjectMapper objectMapper;

    /**
     * {@code RedisConfig}의 생성자입니다.
     * JSON 직렬화/역직렬화에 사용될 {@link ObjectMapper}를 주입받습니다.
     *
     * @param objectMapper JSON 처리를 위한 ObjectMapper 인스턴스.
     *                     Spring 컨텍스트에서 관리되는 ObjectMapper가 주입됩니다.
     */
    public RedisConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Redis 데이터 작업을 위한 {@link RedisTemplate}을 Spring 빈으로 등록합니다. 
     * Redis 키(Key)는 {@link StringRedisSerializer}를 사용하여 문자열로 직렬화하고,
     * 값(Value)은 {@link GenericJackson2JsonRedisSerializer}를 사용하여 JSON 형식으로 직렬화 및 역직렬화합니다. 
     * 해시(Hash) 데이터 타입의 키와 값에 대해서도 동일한 직렬화 방식을 적용합니다. 
     *
     * @param connectionFactory Spring Data Redis가 Redis 서버와의 연결을 관리하기 위해 사용하는 {@link RedisConnectionFactory} 인스턴스 
     * @return 구성된 {@link RedisTemplate<String, Object>} 인스턴스 
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>(); 
        template.setConnectionFactory(connectionFactory); 

        // 키 직렬화: StringRedisSerializer 사용
        template.setKeySerializer(new StringRedisSerializer()); 
        template.setHashKeySerializer(new StringRedisSerializer());

        // 주입된 ObjectMapper를 GenericJackson2JsonRedisSerializer에 사용
        GenericJackson2JsonRedisSerializer jackson2JsonRedisSerializer =
                new GenericJackson2JsonRedisSerializer(objectMapper);
        template.setValueSerializer(jackson2JsonRedisSerializer); 
        template.setHashValueSerializer(jackson2JsonRedisSerializer); 

        template.afterPropertiesSet(); // 설정 적용 
        return template; 
    }

    /**
     * {@link RedisCacheManager}를 Spring 빈으로 등록합니다. 
     * 이 캐시 관리자는 생성 시 외부 설정(`infra.redis.default-cache-timeout-seconds` 프로퍼티)을 통해
     * 주입된 {@code defaultCacheTimeoutSeconds} 값을 기본 캐시 만료 시간으로 사용합니다. 
     *
     * @param redisTemplate Redis 데이터 접근 및 조작을 위해 구성된 {@link RedisTemplate} 인스턴스 
     * @return 구성된 {@link RedisCacheManager} 인스턴스 
     */
    @Bean
    public RedisCacheManager redisCacheManager(RedisTemplate<String, Object> redisTemplate) {
        // 주입받은 defaultCacheTimeoutSeconds를 RedisCacheManager 생성자에 전달
        return new RedisCacheManager(redisTemplate, defaultCacheTimeoutSeconds); 
    }
}
