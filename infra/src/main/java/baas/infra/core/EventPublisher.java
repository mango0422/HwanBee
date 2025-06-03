package baas.infra.core;

/**
 * 일반적인 이벤트를 발행하기 위한 인터페이스.
 * 메시지 브로커(예: Kafka)를 통해 이벤트를 비동기적으로 전송하는 데 사용됩니다.
 *
 * @param <T> 메시지 페이로드의 타입
 */
public interface EventPublisher<T> {
    /**
     * 지정된 토픽으로 메시지를 발행합니다.
     *
     * @param topic 메시지를 발행할 Kafka 토픽
     * @param message 발행할 메시지 객체
     */
    void publish(String topic, T message);
}