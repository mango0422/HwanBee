package baas.infra.kafka;

import org.springframework.context.annotation.Import;
import java.lang.annotation.*;

/**
 * Kafka 인프라 설정을 활성화하는 Spring Boot 어노테이션.
 * 이 어노테이션을 사용하면 {@link KafkaClusterProperties}와 {@link KafkaProducerConfig}가
 * 자동으로 Spring 컨텍스트에 로드되어 Kafka 관련 빈들이 구성됩니다.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import({ KafkaClusterProperties.class, KafkaProducerConfig.class })
public @interface EnableInfraKafka {
    /**
     * Kafka 인프라의 자동 구성을 제어하는 플래그.
     * `infra.kafka.enabled` 프로퍼티를 통해 이 설정을 켜고 끌 수 있습니다.
     *
     * @return 자동 구성 활성화 여부. 기본값은 true입니다.
     */
    boolean autoConfigure() default true;
}