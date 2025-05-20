package baas.infra.kafka.exception;

public interface ConsumerErrorHandler {
    void handleError(String topic, Object payload, Exception ex);
}