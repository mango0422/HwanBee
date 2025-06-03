package baas.infra.core;

/**
 * 보상 가능한 이벤트를 발행하기 위한 인터페이스.
 * 사가(Saga) 패턴과 같이 분산 트랜잭션에서 보상 로직이 필요한 이벤트에 사용됩니다.
 *
 * @param <T> 이벤트 페이로드의 타입
 */
public interface CompensatableEventPublisher<T> {
    /**
     * 보상 가능한 이벤트를 지정된 토픽으로 발행합니다.
     *
     * @param topic 이벤트를 발행할 Kafka 토픽
     * @param payload 이벤트와 함께 전송될 실제 데이터 페이로드
     */
    void publish(String topic, T payload);
}