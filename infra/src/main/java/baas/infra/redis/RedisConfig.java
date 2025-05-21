package baas.infra.redis;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;

/**
 * Redis 관련 설정을 정의하는 Spring `@Configuration` 클래스.
 * {@link RedisTemplate}과 {@link RedisCacheManager}를 Spring 빈으로 등록합니다.
 */
@Configuration
public class RedisConfig {
    /**
     * RedisTemplate을 빈으로 등록합니다.
     * JSON 직렬화 및 역직렬화를 위해 {@link GenericJackson2JsonRedisSerializer}를 기본 Serializer로 사용합니다.
     *
     * @param connectionFactory Redis 연결 팩토리
     * @return Redis 작업을 위한 {@link RedisTemplate} 인스턴스
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setDefaultSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }

    /**
     * {@link RedisCacheManager}를 빈으로 등록합니다.
     *
     * @param redisTemplate Redis 작업을 위한 RedisTemplate
     * @return {@link RedisCacheManager} 인스턴스
     */
    @Bean
    public RedisCacheManager redisCacheManager(RedisTemplate<String, Object> redisTemplate) {
        return new RedisCacheManager(redisTemplate);
    }
}