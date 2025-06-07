package baas.withdrawal.service.cache;

import java.time.Duration;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class IdempotencyService {

	private final RedisTemplate<String, String> redisTemplate;

	public IdempotencyService(RedisTemplate<String, String> redisTemplate) {
		this.redisTemplate = redisTemplate;
	}

	public boolean exists(String key) {
		return Boolean.TRUE.equals(redisTemplate.hasKey(key));
	}

	public void save(String key, String value) {
		redisTemplate.opsForValue().set(key, value, Duration.ofHours(1));
	}

	public String get(String key) {
		return redisTemplate.opsForValue().get(key);
	}
}

