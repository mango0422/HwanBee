package baas.infra.kafka.config;

import baas.infra.core.CompensatableEventPublisher;
import baas.infra.core.EventPublisher;
import baas.infra.kafka.KafkaClusterProperties;
import baas.infra.kafka.KafkaCompensatableEventPublisher;
import baas.infra.kafka.KafkaEventPublisher;
import baas.infra.kafka.exception.ProducerExceptionHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer; // JsonSerializer import

import java.util.Map;

/**
 * Apache Kafka 프로듀서 관련 핵심 구성요소를 설정하고 Spring Bean으로 등록하는 {@code @Configuration} 클래스입니다.
 *
 * <p>이 설정은 {@code infra.kafka.enabled} 프로퍼티 값이 {@code true}이거나 해당 프로퍼티가 정의되지 않은 경우 (기본값 {@code true})에만 활성화됩니다.
 * {@link KafkaClusterProperties}를 통해 주입된 설정을 사용하여 Kafka 메시지 발행에 필요한 주요 빈들을 생성합니다:</p>
 * <ul>
 * <li>{@link ProducerFactory}: Kafka 프로듀서 인스턴스를 생성하는 팩토리입니다.
 * {@link KafkaClusterProperties#buildProducerConfigs()}를 통해 얻은 설정을 사용하며,
 * 메시지 값(value)의 직렬화기로는 {@link JsonSerializer}를 사용하도록 구성됩니다. 키(key)는 문자열로 직렬화됩니다.
 * </li>
 * <li>{@link KafkaTemplate}: Kafka 메시지를 편리하게 전송할 수 있도록 Spring Kafka에서 제공하는 템플릿입니다.
 * 여기서는 값 타입을 {@code Object}로 하는 {@code KafkaTemplate<String, Object>}를 기본으로 등록하여,
 * 다양한 타입의 객체를 JSON으로 직렬화하여 전송할 수 있도록 합니다.
 * </li>
 * <li>{@link EventPublisher}: 일반적인 이벤트를 발행하기 위한 {@code infra} 모듈의 추상화 인터페이스에 대한 Kafka 기반 구현체
 * ({@link KafkaEventPublisher})를 빈으로 등록합니다. 이 빈은 제네릭 타입 {@code <T>}를 가지며,
 * 주입받는 곳의 구체적인 타입에 따라 Spring이 적절한 {@link KafkaTemplate}을 선택하여 주입합니다.
 * (일반적으로 위에서 등록된 {@code KafkaTemplate<String, Object>}가 주입됩니다.)
 * </li>
 * <li>{@link CompensatableEventPublisher}: 보상 가능한 이벤트를 발행하기 위한 {@code infra} 모듈의 추상화 인터페이스에 대한 Kafka 기반 구현체
 * ({@link KafkaCompensatableEventPublisher})를 빈으로 등록합니다. 이 구현체는 내부적으로
 * {@code KafkaTemplate<String, Object>}를 사용하여 {@link baas.infra.kafka.model.CompensatableEvent} 객체를 전송합니다.
 * </li>
 * </ul>
 *
 * @see KafkaClusterProperties
 * @see ProducerFactory
 * @see KafkaTemplate
 * @see EventPublisher
 * @see KafkaEventPublisher
 * @see CompensatableEventPublisher
 * @see KafkaCompensatableEventPublisher
 * @see ProducerExceptionHandler
 */
@Configuration
@ConditionalOnProperty(prefix = "infra.kafka", name = "enabled", havingValue = "true", matchIfMissing = true) // infra.kafka.enabled=true일 때만 활성화
public class KafkaProducerConfig {

    private final KafkaClusterProperties props; // Kafka 클러스터 및 공통 속성 주입
    private final ObjectMapper objectMapper; // JSON 직렬화를 위한 ObjectMapper 주입

    /**
     * {@code KafkaProducerConfig}의 생성자입니다.
     * {@link KafkaClusterProperties} 빈을 주입받아 프로듀서 관련 설정을 초기화하는 데 사용합니다.
     *
     * @param props 주입될 {@link KafkaClusterProperties} 인스턴스. Kafka 연결 정보, 프로듀서 옵션 등을 포함합니다.
     */
    public KafkaProducerConfig(KafkaClusterProperties props, ObjectMapper objectMapper) {
        this.props = props;
        this.objectMapper = objectMapper;
    }

    /**
     * Kafka 프로듀서 인스턴스를 생성하기 위한 {@link ProducerFactory}를 빈으로 등록합니다.
     * {@link KafkaClusterProperties#buildProducerConfigs()} 메소드를 호출하여 Kafka 프로듀서에 필요한
     * 설정값들(예: bootstrap servers, acks, retries, serializers 등)을 가져옵니다.
     * 기본적으로 메시지 키(key)는 {@link org.apache.kafka.common.serialization.StringSerializer}를 사용하고,
     * 메시지 값(value)은 {@link JsonSerializer}를 사용하여 Java 객체를 JSON 문자열로 직렬화합니다.
     * 이 {@code ProducerFactory}는 이후 {@link KafkaTemplate}을 생성하는 데 사용됩니다.
     *
     * @return 구성된 {@link ProducerFactory<String, Object>} 인스턴스.
     * 키는 {@code String} 타입, 값은 {@code Object} 타입으로 지정되어 다양한 객체 전송이 가능합니다.
     */
    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        // KafkaClusterProperties에서 프로듀서 설정 빌드 (키/값 직렬화기 포함)
        Map<String, Object> producerProps = props.buildProducerConfigs();
        DefaultKafkaProducerFactory<String, Object> factory = new DefaultKafkaProducerFactory<>(producerProps);
        factory.setKeySerializer(new StringSerializer());
        // 중앙 ObjectMapper로 JsonSerializer 구성
        JsonSerializer<Object> valueSerializer = new JsonSerializer<>(objectMapper);
        // valueSerializer.setAddTypeInfo(false); // 필요시 타입 정보 헤더 추가 여부 설정
        factory.setValueSerializer(valueSerializer);
        return factory;
    }

    /**
     * Kafka 메시지 전송을 위한 {@link KafkaTemplate}을 빈으로 등록합니다.
     * 이 {@code KafkaTemplate}은 위에서 정의한 {@link #producerFactory()}를 사용하여 생성됩니다.
     * 키(key)는 {@code String} 타입, 값(value)은 {@code Object} 타입으로 설정된 {@code KafkaTemplate<String, Object>}가 생성되어,
     * 다양한 종류의 객체를 Kafka 토픽으로 발행할 수 있게 됩니다. 값 객체는 {@link JsonSerializer}에 의해 JSON으로 직렬화됩니다.
     * 이 빈은 {@link EventPublisher} 및 {@link CompensatableEventPublisher}의 Kafka 구현체에 주입되어 사용됩니다.
     *
     * @return {@link KafkaTemplate<String,Object>} 타입의 인스턴스.
     */
    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> producerFactory) {
        return new KafkaTemplate<>(producerFactory); // 위에서 생성한 producerFactory() 사용
    }

    /**
     * 일반적인 이벤트를 Kafka로 발행하기 위한 {@link EventPublisher}의 구현체인 {@link KafkaEventPublisher}를 빈으로 등록합니다.
     * 이 메소드는 제네릭 타입 {@code <T>}를 사용하여 정의되었으며, Spring의 의존성 주입 메커니즘은
     * 이 빈이 주입되는 지점의 컨텍스트에 따라 적절한 타입의 {@link KafkaTemplate} (여기서는 주로 위에서 정의한
     * {@code KafkaTemplate<String, Object>})을 찾아 주입합니다.
     * 메시지 발행 중 발생하는 예외는 주입된 {@link ProducerExceptionHandler}를 통해 처리됩니다.
     *
     * @param objectKafkaTemplate 메시지 전송에 사용될 {@link KafkaTemplate}. Spring이 컨텍스트에 맞는 적절한 타입의 템플릿을 주입합니다.
     * (예: {@code KafkaTemplate<String, Object>} 또는 특정 타입 {@code KafkaTemplate<String, MyCustomType>})
     * @param producerExceptionHandler 프로듀서에서 메시지 발행 중 예외 발생 시 이를 처리하기 위한 핸들러.
     * @param <T>                        발행할 메시지 페이로드의 타입.
     * @return {@link KafkaEventPublisher} 인스턴스로, {@link EventPublisher} 인터페이스를 구현합니다.
     */
    @Bean
    public <T> EventPublisher<T> kafkaEventPublisher(
            // Spring이 주입 시점에 T 타입을 결정하여 적절한 KafkaTemplate<String, T>를 주입하려고 시도.
            // 대부분의 경우 KafkaTemplate<String, Object>가 주입될 것임.
            @Qualifier("kafkaTemplate") KafkaTemplate<String, Object> objectKafkaTemplate,
            ProducerExceptionHandler producerExceptionHandler) {
        return new KafkaEventPublisher<>(objectKafkaTemplate, producerExceptionHandler);
    }

    /**
     * 사가(Saga) 패턴 등에서 사용되는 보상 가능한 이벤트를 Kafka로 발행하기 위한
     * {@link CompensatableEventPublisher}의 구현체인 {@link KafkaCompensatableEventPublisher}를 빈으로 등록합니다.
     * {@link KafkaCompensatableEventPublisher}의 생성자는 명시적으로 {@code KafkaTemplate<String, Object>}를 요구하도록
     * 수정되었으므로 (또는 그렇게 가정하고), 여기서는 해당 타입의 {@code KafkaTemplate} 빈을 직접 주입받습니다.
     * 이를 통해 {@link baas.infra.kafka.model.CompensatableEvent} 객체를 발행하며, 이 객체는 다양한 타입의 페이로드를 포함할 수 있습니다.
     * 메시지 발행 중 발생하는 예외는 주입된 {@link ProducerExceptionHandler}를 통해 처리됩니다.
     *
     * @param kafkaTemplate            보상 가능한 이벤트 객체 ({@link baas.infra.kafka.model.CompensatableEvent}) 전송에 사용될
     * {@code KafkaTemplate<String, Object>} 타입의 빈.
     * @param handler                  프로듀서에서 메시지 발행 중 예외 발생 시 이를 처리하기 위한 핸들러.
     * @return {@link KafkaCompensatableEventPublisher<Object>} 인스턴스로, {@link CompensatableEventPublisher} 인터페이스를 구현합니다.
     * 페이로드 타입은 {@code Object}로 지정되어 다양한 실제 페이로드 타입을 처리할 수 있습니다.
     */
    @Bean
    public CompensatableEventPublisher<Object> kafkaCompensatableEventPublisher(
            KafkaTemplate<String, Object> kafkaTemplate, // KafkaTemplate<String, Object> 타입을 명시적으로 주입받음
            ProducerExceptionHandler handler) {
        // KafkaCompensatableEventPublisher 생성자가 KafkaTemplate<String, Object>를 받으므로 캐스팅 불필요
        return new KafkaCompensatableEventPublisher<>(kafkaTemplate, handler);
    }
}