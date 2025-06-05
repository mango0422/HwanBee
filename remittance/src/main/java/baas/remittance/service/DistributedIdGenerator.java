package baas.remittance.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class DistributedIdGenerator {
    private final StringRedisTemplate redisTemplate;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    public DistributedIdGenerator(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String generateTxId(String prefix) {
        String date = LocalDate.now().format(DATE_FORMAT);
        // 키 예: "seq:DEP:20250605"
        String seqKey = String.format("seq:%s:%s", prefix, date);

        Long seq = redisTemplate.opsForValue().increment(seqKey);

        // seq가 null이 아니고, 값이 1인 경우에만 TTL 설정
        if (seq != null && seq == 1L) {
            long secondsUntilMidnight = Duration.between(
                    LocalDateTime.now(),
                    LocalDate.now().plusDays(1).atStartOfDay()
            ).getSeconds();
            redisTemplate.expire(seqKey, Duration.ofSeconds(secondsUntilMidnight));
        }

        String seqStr = String.format("%06d", (seq != null ? seq : 0) % 1_000_000);
        return String.format("%s-%s-%s", prefix, date, seqStr);
    }
}