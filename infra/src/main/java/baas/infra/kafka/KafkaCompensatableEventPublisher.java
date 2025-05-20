package baas.infra.kafka;

import baas.infra.core.CompensatableEventPublisher;
import baas.infra.kafka.exception.ProducerExceptionHandler;
import baas.infra.kafka.model.CompensatableEvent;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.LocalDateTime;

public class KafkaCompensatableEventPublisher<T> implements CompensatableEventPublisher<T> {

    private final KafkaTemplate<String, CompensatableEvent<T>> kafkaTemplate;
    private final ProducerExceptionHandler producerExceptionHandler;

    public KafkaCompensatableEventPublisher(KafkaTemplate<String, CompensatableEvent<T>> kafkaTemplate, ProducerExceptionHandler producerExceptionHandler) {
        this.kafkaTemplate = kafkaTemplate;
        this.producerExceptionHandler = producerExceptionHandler;
    }

    @Override
    public void publish(String topic, String sagaId, String stepName, T payload) {
        CompensatableEvent<T> event = new CompensatableEvent<>(sagaId, stepName, payload, LocalDateTime.now());
        kafkaTemplate.send(topic, event);
    }
}
