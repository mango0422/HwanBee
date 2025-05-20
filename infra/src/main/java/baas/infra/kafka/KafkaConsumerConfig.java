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

@Configuration
@ConditionalOnProperty(prefix = "infra.kafka", name = "enabled", havingValue = "true", matchIfMissing = true)
public class KafkaConsumerConfig {

    private final KafkaClusterProperties props;

    public KafkaConsumerConfig(KafkaClusterProperties props) {
        this.props = props;
    }

    @Bean
    public ConsumerFactory<String, Object> consumerFactory() {
        Map<String, Object> cfg = props.buildConsumerConfigs();
        return new DefaultKafkaConsumerFactory<>(cfg);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory(
            ConsumerFactory<String, Object> cf,
            ConsumerErrorHandler errorHandler) {
        ConcurrentKafkaListenerContainerFactory<String, Object> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(cf);
        CommonErrorHandler commonErrorHandler = new DefaultErrorHandler(
                // 예시: 고정 재시도 없이 즉시 에러 처리
                (record, exception) ->
                        errorHandler.handleError(record.topic(), record.value(), exception)
        );
        factory.setCommonErrorHandler(commonErrorHandler);
        return factory;
    }
}
