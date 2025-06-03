package baas.remittance.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "remittance")
public class RemittanceProperties {
    /**
     * 송금 사가 멱등성 캐시 TTL (기본 10분)
     * application.yaml - remittance.idempotency-tto: 10m
     * 송금 트랜잭션의 멱등성 보장을 위해 Redis 캐시를 사용합니다.
     */
    private Duration idempotencyTtl = Duration.ofMinutes(10);

    /** 상태 캐시 TTL (기본 5분) */
    private Duration statusCacheTtl = Duration.ofMinutes(5);
}
