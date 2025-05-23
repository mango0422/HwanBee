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
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.Map;

/**
 * Kafka 프로듀서 관련 설정을 정의하는 Spring Configuration 클래스입니다.
 *
 * <p>`infra.kafka.enabled` 프로퍼티가 `true`이거나 설정되지 않은 경우에만 이 설정이 활성화됩니다.
 * {@link KafkaTemplate}, {@link ProducerFactory}, {@link EventPublisher} 및 {@link CompensatableEventPublisher} 등의 Bean이 이 클래스에서 등록됩니다.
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
     * Kafka 프로듀서를 위한 {@link ProducerFactory} Bean을 생성합니다.
     * {@link KafkaClusterProperties}의 설정 값을 기반으로 구성되며,
     * 값(Value) 직렬화기로 {@link JsonSerializer}를 사용하도록 명시합니다.
     *
     * @return Kafka 메시지를 전송하기 위한 {@link ProducerFactory}
     */
    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        Map<String, Object> producerProps = props.buildProducerConfigs();
        // buildProducerConfigs에서 VALUE_SERIALIZER_CLASS_CONFIG가 이미 JsonSerializer.class로 설정되어 있습
        // 따라서 여기서 다시 설정할 필요는 없습니다.
        // producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        return new DefaultKafkaProducerFactory<>(producerProps);
    }

    /**
     * Kafka 메시지 전송에 사용되는 {@link KafkaTemplate} Bean을 등록합니다.
     * {@code KafkaTemplate<String, Object>} 타입으로 생성되어 다양한 객체 전송에 사용될 수 있습니다.
     *
     * @return {@link KafkaTemplate} 인스턴스
     */
    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    /**
     * {@link EventPublisher}의 Kafka 구현체인 {@link KafkaEventPublisher}를 빈으로 등록합니다.
     * 제네릭 타입 {@code <T>}로 정의되어, 주입받는 곳의 타입에 따라 {@link KafkaTemplate}이 선택됩니다.
     * 주로 {@code KafkaTemplate<String, Object>}가 주입됩니다.
     *
     * @param tmpl 일반 메시지 전송을 위한 KafkaTemplate
     * @param producerExceptionHandler 프로듀서 예외 처리를 위한 핸들러
     * @param <T> 메시지 페이로드의 타입
     * @return {@link EventPublisher} 구현체
     */
    @Bean
    public <T> EventPublisher<T> kafkaEventPublisher(
            KafkaTemplate<String, T> tmpl, // Spring이 적절한 KafkaTemplate 주입 (주로 KafkaTemplate<String, Object>)
            ProducerExceptionHandler producerExceptionHandler) {
        return new KafkaEventPublisher<>(tmpl, producerExceptionHandler);
    }

    /**
     * {@link CompensatableEventPublisher}의 Kafka 구현체인 {@link KafkaCompensatableEventPublisher}를 빈으로 등록합니다.
     * {@link KafkaCompensatableEventPublisher}의 생성자가 {@code KafkaTemplate<String, Object>}를 받도록 수정되었으므로,
     * 여기서는 타입 캐스팅 없이 {@code KafkaTemplate<String, Object>} 타입의 빈을 직접 주입합니다.
     *
     * @param kafkaTemplate 보상 가능한 이벤트 전송을 위한 KafkaTemplate ({@code KafkaTemplate<String, Object>})
     * @param handler 프로듀서 예외 처리를 위한 핸들러
     * @return {@link KafkaCompensatableEventPublisher} 인스턴스
     */
    @Bean
    public CompensatableEventPublisher<Object> kafkaCompensatableEventPublisher(
            KafkaTemplate<String, Object> kafkaTemplate, // KafkaTemplate<String, Object> 타입으로 직접 주입
            ProducerExceptionHandler handler) {
        // KafkaCompensatableEventPublisher 생성자가 KafkaTemplate<String, Object>를 받으므로 캐스팅 불필요
        return new KafkaCompensatableEventPublisher<>(kafkaTemplate, handler);
    }
}