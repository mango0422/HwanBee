package baas.infra.kafka;

import org.springframework.context.annotation.Import;
import java.lang.annotation.*;

/**
 * Kafka 인프라 구성을 활성화하는 커스텀 Spring Boot 어노테이션입니다.
 *
 * <p>이 어노테이션을 애플리케이션의 {@code @Configuration} 클래스에 선언하면,
 * Kafka 관련 핵심 설정 클래스들이 자동으로 import 되어 필요한 Bean들이 Spring Application Context에 등록됩니다.
 * 현재 import 되는 설정 클래스는 다음과 같습니다:
 * <ul>
 * <li>{@link KafkaClusterProperties} - Kafka 클러스터 및 클라이언트 관련 프로퍼티 설정</li>
 * <li>{@link KafkaProducerConfig} - Kafka 메시지 프로듀서 설정</li>
 * <li>{@link KafkaConsumerConfig} - Kafka 메시지 컨슈머 설정</li>
 * <li>{@link KafkaExceptionHandlersConfig} - Kafka 예외 처리 핸들러 기본 설정</li>
 * </ul>
 *
 * <p>본 라이브러리의 Kafka 기능 활성화 여부는 {@code infra.kafka.enabled} 프로퍼티를 통해 제어됩니다.
 * 각 import 된 설정 클래스 내부의 {@code @ConditionalOnProperty} 어노테이션이 이 프로퍼티 값을 참조하여
 * 최종적으로 해당 설정의 적용 여부를 결정합니다. (기본값: {@code true})
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import({
        KafkaClusterProperties.class,
        KafkaProducerConfig.class,
        KafkaConsumerConfig.class,
        KafkaExceptionHandlersConfig.class
})
public @interface EnableInfraKafka {
}