package baas.infra.test;

import baas.infra.kafka.KafkaEventPublisher;
import baas.infra.redis.RedisCacheManager;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.UUID;

@RestController
public class InfraTestController {

    private final KafkaEventPublisher<Object> kafkaPublisher;
    private final RedisCacheManager redisCacheManager;
    private final RedisTemplate<String, Object> redisTemplate; // Lock은 직접 RedisTemplate 써야 함

    public InfraTestController(KafkaEventPublisher<Object> kafkaPublisher,
                               RedisCacheManager redisCacheManager,
                               RedisTemplate<String, Object> redisTemplate) {
        this.kafkaPublisher = kafkaPublisher;
        this.redisCacheManager = redisCacheManager;
        this.redisTemplate = redisTemplate;
    }

    // Redis 캐시 put
    @GetMapping("/redis/put")
    public String putRedis(@RequestParam String key, @RequestParam String value) {
        redisCacheManager.put(key, value, 300); // 5분 유지
        return "Saved to Redis!";
    }

    // Redis 캐시 get
    @GetMapping("/redis/get")
    public String getRedis(@RequestParam String key) {
        String value = redisCacheManager.get(key, String.class);
        return value != null ? value : "No value";
    }

    // Kafka 메시지 publish (String)
    @GetMapping("/kafka/publish")
    public String publishKafka(@RequestParam String topic, @RequestParam String message) {
        kafkaPublisher.publish(topic, message);
        return "Published to Kafka!";
    }

    // Redis Lock 획득
    @PostMapping("/redis/lock/acquire")
    public String acquireLock(@RequestParam String key) {
        Boolean success = redisTemplate.opsForValue().setIfAbsent(key, "LOCKED", Duration.ofSeconds(30));
        return success != null && success ? "Lock Acquired" : "Failed to Acquire Lock";
    }

    // Redis Lock 해제
    @PostMapping("/redis/lock/release")
    public String releaseLock(@RequestParam String key) {
        redisTemplate.delete(key);
        return "Lock Released";
    }

    // Kafka 보상 트랜잭션 발행 (JSON 본문)
    @PostMapping("/kafka/compensation/publish")
    public String publishCompensation(@RequestBody CompensationEventDto event) {
        kafkaPublisher.publish("compensation-topic", event);
        return "Compensation Event Published!";
    }
}
