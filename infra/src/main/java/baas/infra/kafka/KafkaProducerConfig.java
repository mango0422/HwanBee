package baas.infra.kafka;

import baas.infra.core.CompensatableEventPublisher;
import baas.infra.core.EventPublisher;
import baas.infra.kafka.exception.ProducerExceptionHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import baas.infra.kafka.model.CompensatableEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Kafka 프로듀서 관련 설정을 정의하는 Spring `@Configuration` 클래스.
 * `infra.kafka.enabled` 프로퍼티가 `true`로 설정된 경우 (또는 설정되지 않은 경우)에만 활성화됩니다.
 * 프로듀서 팩토리, KafkaTemplate, 그리고 {@link EventPublisher} 및
 * {@link CompensatableEventPublisher}의 Kafka 구현체들을 빈으로 등록합니다.
 */
@Configuration
@ConditionalOnProperty(prefix = "infra.kafka", name = "enabled", havingValue = "true", matchIfMissing = true)
public class KafkaProducerConfig {

    private final KafkaClusterProperties props;

    /**
     * KafkaProducerConfig의 생성자.
     *
     * @param props Kafka 클러스터 속성 ({@link KafkaClusterProperties})
     */
    public KafkaProducerConfig(KafkaClusterProperties props) {
        this.props = props;
    }

    /**
     * Kafka 프로듀서 팩토리를 빈으로 등록합니다.
     * {@link KafkaClusterProperties}를 사용하여 프로듀서 설정을 빌드합니다.
     *
     * @return Kafka 메시지를 생성하기 위한 {@link ProducerFactory} 인스턴스
     */
    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        Map<String, Object> cfg = new HashMap<>(props.buildProducerConfigs());
        return new DefaultKafkaProducerFactory<>(cfg);
    }

    /**
     * KafkaTemplate을 빈으로 등록합니다.
     * {@link ProducerFactory}를 사용하여 KafkaTemplate을 생성합니다.
     *
     * @return Kafka 메시지 전송에 사용될 {@link KafkaTemplate} 인스턴스
     */
    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    /**
     * {@link EventPublisher}의 Kafka 구현체인 {@link KafkaEventPublisher}를 빈으로 등록합니다.
     *
     * @param tmpl 일반 메시지 전송을 위한 KafkaTemplate
     * @param producerExceptionHandler 프로듀서 예외 처리를 위한 핸들러
     * @param <T> 메시지 페이로드의 타입
     * @return {@link KafkaEventPublisher} 인스턴스
     */
    @Bean
    public <T> EventPublisher<T> kafkaEventPublisher(
            KafkaTemplate<String, T> tmpl,
            ProducerExceptionHandler producerExceptionHandler) {
        return new KafkaEventPublisher<>(tmpl, producerExceptionHandler);
    }

    /**
     * {@link CompensatableEventPublisher}의 Kafka 구현체인 {@link KafkaCompensatableEventPublisher}를 빈으로 등록합니다.
     *
     * @param tmpl 보상 가능한 이벤트 전송을 위한 KafkaTemplate (CompensatableEvent 타입)
     * @param producerExceptionHandler 프로듀서 예외 처리를 위한 핸들러
     * @param <T> 보상 가능한 이벤트 페이로드의 타입
     * @return {@link KafkaCompensatableEventPublisher} 인스턴스
     */
    @Bean
    public <T> CompensatableEventPublisher<T> kafkaCompensatableEventPublisher(
            KafkaTemplate<String, CompensatableEvent<T>> tmpl,
            ProducerExceptionHandler producerExceptionHandler) {
        return new KafkaCompensatableEventPublisher<>(tmpl, producerExceptionHandler);
    }

}