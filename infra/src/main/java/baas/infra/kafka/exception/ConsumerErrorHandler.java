package baas.infra.kafka.exception;

/**
 * Kafka 메시지 소비 중 발생하는 예외를 처리하기 위한 인터페이스.
 * 다양한 컨슈머 예외 상황에 대한 공통 처리 로직을 정의합니다.
 */
public interface ConsumerErrorHandler {
    /**
     * Kafka 메시지 소비 중 발생한 예외를 처리합니다.
     *
     * @param topic 메시지를 소비하려던 토픽
     * @param payload 소비하려던 메시지 객체
     * @param ex 발생한 예외
     */
    void handleError(String topic, Object payload, Exception ex);
}