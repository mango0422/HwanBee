package baas.infra.core;

public interface CompensatableEventPublisher<T> {
    void publish(String topic, String sagaId, String stepName, T payload);
}
