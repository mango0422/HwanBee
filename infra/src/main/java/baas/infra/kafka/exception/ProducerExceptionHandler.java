package baas.infra.kafka.exception;

public interface ProducerExceptionHandler {
    /**
     * @param topic   전송하려던 토픽
     * @param payload 발행하려던 메시지 객체
     * @param ex      발생한 예외
     */
    void handlePublishError(String topic, Object payload, Throwable ex);
}