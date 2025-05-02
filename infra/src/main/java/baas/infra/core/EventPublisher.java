package baas.infra.core;

public interface EventPublisher<T> {
    void publish(String topic, T message);
}