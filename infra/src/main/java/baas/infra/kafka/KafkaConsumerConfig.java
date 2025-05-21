// src/main/java/baas/infra/kafka/KafkaConsumerConfig.java
package baas.infra.kafka;

import baas.infra.kafka.exception.ConsumerErrorHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.*;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DefaultErrorHandler;

import java.util.Map;

/**
 * Kafka 컨슈머 관련 설정을 정의하는 Spring `@Configuration` 클래스.
 * `infra.kafka.enabled` 프로퍼티가 `true`로 설정된 경우 (또는 설정되지 않은 경우)에만 활성화됩니다.
 * 컨슈머 팩토리와 리스너 컨테이너 팩토리를 빈으로 등록하여 Kafka 메시지 소비를 설정합니다.
 */
@Configuration
@ConditionalOnProperty(prefix = "infra.kafka", name = "enabled", havingValue = "true", matchIfMissing = true)
public class KafkaConsumerConfig {

    private final KafkaClusterProperties props;

    /**
     * KafkaConsumerConfig의 생성자.
     *
     * @param props Kafka 클러스터 속성 ({@link KafkaClusterProperties})
     */
    public KafkaConsumerConfig(KafkaClusterProperties props) {
        this.props = props;
    }

    /**
     * Kafka 컨슈머 팩토리를 빈으로 등록합니다.
     * {@link KafkaClusterProperties}를 사용하여 컨슈머 설정을 빌드합니다.
     *
     * @return Kafka 메시지를 소비하기 위한 {@link ConsumerFactory} 인스턴스
     */
    @Bean
    public ConsumerFactory<String, Object> consumerFactory() {
        Map<String, Object> cfg = props.buildConsumerConfigs();
        return new DefaultKafkaConsumerFactory<>(cfg);
    }

    /**
     * Kafka 리스너 컨테이너 팩토리를 빈으로 등록합니다.
     * {@link ConsumerFactory}를 설정하고, 메시지 소비 중 발생하는 공통 에러를 처리하기 위한
     * {@link ConsumerErrorHandler}를 주입받아 설정합니다.
     *
     * @param cf Kafka 컨슈머 팩토리
     * @param errorHandler 컨슈머 에러 처리를 위한 핸들러
     * @return Kafka 메시지 리스너를 위한 {@link ConcurrentKafkaListenerContainerFactory} 인스턴스
     */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory(
            ConsumerFactory<String, Object> cf,
            ConsumerErrorHandler errorHandler) {
        ConcurrentKafkaListenerContainerFactory<String, Object> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(cf);
        // DefaultErrorHandler를 사용하여 예외 처리 로직을 ConsumerErrorHandler로 위임합니다.
        CommonErrorHandler commonErrorHandler = new DefaultErrorHandler(
                (record, exception) ->
                        errorHandler.handleError(record.topic(), record.value(), exception)
        );
        factory.setCommonErrorHandler(commonErrorHandler);
        return factory;
    }
}