package baas.infra.kafka.exception;

/**
 * Kafka 메시지 발행 중 발생하는 예외를 처리하기 위한 인터페이스.
 * 프로듀서의 전송 실패 상황에 대한 공통 처리 로직을 정의합니다.
 */
public interface ProducerExceptionHandler {
    /**
     * Kafka 메시지 발행 중 발생한 예외를 처리합니다.
     *
     * @param topic 전송하려던 토픽
     * @param payload 발행하려던 메시지 객체
     * @param ex 발생한 예외
     */
    void handlePublishError(String topic, Object payload, Throwable ex);
}