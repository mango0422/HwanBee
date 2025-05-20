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

@Configuration
@ConditionalOnProperty(prefix = "infra.kafka", name = "enabled", havingValue = "true", matchIfMissing = true)
public class KafkaProducerConfig {

    private final KafkaClusterProperties props;

    public KafkaProducerConfig(KafkaClusterProperties props) {
        this.props = props;
    }

    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        Map<String, Object> cfg = new HashMap<>(props.buildProducerConfigs());
        return new DefaultKafkaProducerFactory<>(cfg);
    }

    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    @Bean
    public <T> EventPublisher<T> kafkaEventPublisher(
            KafkaTemplate<String, T> tmpl,
            ProducerExceptionHandler producerExceptionHandler) {
        return new KafkaEventPublisher<>(tmpl, producerExceptionHandler);
    }

    @Bean
    public <T> CompensatableEventPublisher<T> kafkaCompensatableEventPublisher(
            KafkaTemplate<String, CompensatableEvent<T>> tmpl,
            ProducerExceptionHandler producerExceptionHandler) {
        return new KafkaCompensatableEventPublisher<>(tmpl, producerExceptionHandler);
    }

}
