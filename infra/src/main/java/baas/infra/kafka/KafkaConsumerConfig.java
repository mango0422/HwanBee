package baas.infra.kafka;

import baas.infra.kafka.exception.ConsumerErrorHandler;
import org.apache.kafka.common.TopicPartition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaOperations;
// import org.springframework.kafka.core.KafkaTemplate; // KafkaOperations로 대체 가능
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

import java.util.Map; //

/**
 * Kafka 컨슈머 관련 설정을 정의하는 Spring {@code @Configuration} 클래스입니다.
 * {@code infra.kafka.enabled} 프로퍼티가 {@code true}로 설정된 경우 (또는 해당 프로퍼티가 없는 경우 기본값으로)에만 활성화됩니다.
 * Kafka 메시지 소비를 위한 컨슈머 팩토리와 리스너 컨테이너 팩토리를 빈으로 등록합니다.
 * DLT(Dead Letter Topic) 처리 및 컨슈머 동시성 설정 기능을 포함합니다.
 */
@Configuration //
@ConditionalOnProperty(prefix = "infra.kafka", name = "enabled", havingValue = "true", matchIfMissing = true) //
public class KafkaConsumerConfig {

    private final KafkaClusterProperties props; //
    private final KafkaOperations<String, Object> kafkaOperations; // DLT 발행을 위해 주입

    /**
     * KafkaConsumerConfig의 생성자입니다.
     * {@link KafkaOperations}는 DLT(Dead Letter Topic)로 메시지를 발행할 때 사용되며,
     * Spring Kafka는 일반적으로 {@link org.springframework.kafka.core.KafkaTemplate} 빈을 통해 이 인터페이스의 구현체를 주입합니다.
     *
     * @param props Kafka 클러스터 및 클라이언트 설정을 담고 있는 {@link KafkaClusterProperties} 객체
     * @param kafkaOperations Kafka 메시지 발행 등 다양한 작업을 수행하기 위한 인터페이스 (DLT 발행에 사용)
     */
    public KafkaConsumerConfig(KafkaClusterProperties props, KafkaOperations<String, Object> kafkaOperations) {
        this.props = props; //
        this.kafkaOperations = kafkaOperations; //
    }

    /**
     * Kafka 컨슈머 팩토리를 생성하여 빈으로 등록합니다.
     * {@link KafkaClusterProperties}에 정의된 설정을 사용하여 컨슈머의 기본 동작을 구성합니다.
     * 메시지 값(value)의 역직렬화에 사용될 {@link org.springframework.kafka.support.serializer.JsonDeserializer}의
     * 신뢰 패키지(trusted packages) 설정 등은 {@link KafkaClusterProperties#buildConsumerConfigs()} 내부에서 처리됩니다.
     *
     * @return Kafka 메시지를 소비하기 위한 {@link ConsumerFactory} 인스턴스
     */
    @Bean
    public ConsumerFactory<String, Object> consumerFactory() {
        Map<String, Object> cfg = props.buildConsumerConfigs(); //
        return new org.springframework.kafka.core.DefaultKafkaConsumerFactory<>(cfg); //
    }

    /**
     * Kafka 메시지 리스너를 위한 {@link ConcurrentKafkaListenerContainerFactory}를 생성하여 빈으로 등록합니다.
     * 주입된 {@link ConsumerFactory}를 사용하며, 컨슈머의 동시성(concurrency) 수준을 {@link KafkaClusterProperties}의 설정에 따라 조정합니다.
     * 메시지 처리 중 발생하는 예외는 {@link KafkaClusterProperties}의 DLT 설정에 따라 처리됩니다.
     * DLT가 활성화된 경우, 지정된 횟수만큼 재시도 후 메시지를 DLT로 발행하는 {@link DeadLetterPublishingRecoverer}를 사용합니다.
     * DLT가 비활성화된 경우, 주입된 {@link ConsumerErrorHandler}를 사용하여 예외를 처리합니다.
     *
     * @param cf Kafka 컨슈머 팩토리
     * @param customErrorHandler DLT가 비활성화되었을 때 사용될 사용자 정의 {@link ConsumerErrorHandler}
     * @return Kafka 메시지 리스너 컨테이너를 생성하기 위한 팩토리 인스턴스
     */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory(
            ConsumerFactory<String, Object> cf,
            ConsumerErrorHandler customErrorHandler) {
        ConcurrentKafkaListenerContainerFactory<String, Object> factory = //
                new ConcurrentKafkaListenerContainerFactory<>(); //
        factory.setConsumerFactory(cf); //

        // 컨슈머 동시성(concurrency) 설정
        if (props.getConsumerConcurrency() > 0) { //
            factory.setConcurrency(props.getConsumerConcurrency()); //
        }

        // 에러 핸들러 설정
        DefaultErrorHandler errorHandler; //
        KafkaClusterProperties.DltProperties dltProperties = props.getDlt(); //
        if (dltProperties.isEnabled()) { //
            // DLT 활성화 시: DeadLetterPublishingRecoverer 사용
            DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaOperations, //
                    (record, ex) -> new TopicPartition(record.topic() + dltProperties.getTopicSuffix(), -1)); // -1: Kafka가 파티션 선택

            // DLT 전송 전 재시도 설정 (KafkaClusterProperties 에서 설정값 가져옴)
            // maxAttempts는 초기 시도를 포함하므로, FixedBackOff에는 maxAttempts - 1 을 전달해야 함
            long maxAttempts = dltProperties.getRetryAttempts(); //
            if (maxAttempts <= 0) maxAttempts = 1; // 최소 1번은 시도하도록 (DLT 즉시 전송 방지)

            errorHandler = new DefaultErrorHandler(recoverer, new FixedBackOff(dltProperties.getRetryIntervalMs(), maxAttempts - 1)); //
        } else { //
            // DLT 비활성화 시: 주입받은 customErrorHandler 사용 (기본은 로깅)
            errorHandler = new DefaultErrorHandler( //
                    (record, exception) ->
                            customErrorHandler.handleError(record.topic(), record.value(), exception) //
            );
        }
        // 특정 예외는 재시도하지 않도록 설정 가능
        // errorHandler.addNotRetryableExceptions(NonRetryableException.class); //

        factory.setCommonErrorHandler(errorHandler); //
        return factory; //
    }
}