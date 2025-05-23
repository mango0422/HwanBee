package baas.infra.redis;

import org.springframework.beans.factory.annotation.Value;  // 외부 설정값 주입을 위해 추가
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory; 
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;  // 키 직렬화기 명시를 위해 추가

/**
 * Redis 관련 설정을 정의하는 Spring {@code @Configuration} 클래스입니다. 
 * 이 클래스는 {@link RedisTemplate}과 {@link RedisCacheManager}를 Spring 빈으로 등록합니다. 
 * {@link RedisCacheManager}의 기본 캐시 만료 시간은 외부 프로퍼티 파일 (예: `application.properties` 또는 `application.yml`)에서
 * `infra.redis.default-cache-timeout-seconds` 키를 통해 주입받도록 설정됩니다. 
 * {@link RedisTemplate} 구성 시, 키(key)는 {@link StringRedisSerializer}를, 값(value)은 {@link GenericJackson2JsonRedisSerializer}를
 * 사용하여 각각 직렬화하도록 명시적으로 지정합니다. 
 */
@Configuration 
public class RedisConfig {

    /**
     * Redis 캐시의 기본 만료 시간 (초 단위)입니다. 
     * 이 값은 `application.properties` 또는 `application.yml` 파일에서
     * {@code infra.redis.default-cache-timeout-seconds} 프로퍼티를 통해 설정할 수 있습니다. 
     * 해당 프로퍼티가 설정되어 있지 않은 경우, 기본값으로 300초(5분)가 사용됩니다. 
     */
    @Value("${infra.redis.default-cache-timeout-seconds:300}") 
    private long defaultCacheTimeoutSeconds; 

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

        // 값 직렬화: GenericJackson2JsonRedisSerializer 사용
        GenericJackson2JsonRedisSerializer jackson2JsonRedisSerializer = new GenericJackson2JsonRedisSerializer(); 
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