package baas.infra.kafka;

import baas.infra.core.EventPublisher;
import org.springframework.kafka.core.KafkaTemplate;

public class KafkaEventPublisher<T> implements EventPublisher<T> {

    private final KafkaTemplate<String, T> kafkaTemplate;

    public KafkaEventPublisher(KafkaTemplate<String, T> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publish(String topic, T message) {
        kafkaTemplate.send(topic, message);
    }
}
