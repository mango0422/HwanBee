package baas.infra.kafka;

import baas.infra.core.CompensatableEventPublisher;
import baas.infra.kafka.exception.ProducerExceptionHandler;
import baas.infra.kafka.model.CompensatableEvent;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.LocalDateTime;

/**
 * Kafka를 통해 보상 가능한 이벤트를 발행하는 구현체.
 * {@link CompensatableEventPublisher} 인터페이스를 구현하며,
 * 사가(Saga) 패턴에서 사용되는 보상 이벤트를 발행하는 데 특화되어 있습니다.
 *
 * @param <T> 이벤트 페이로드의 타입
 */
public class KafkaCompensatableEventPublisher<T> implements CompensatableEventPublisher<T> {

    private final KafkaTemplate<String, CompensatableEvent<T>> kafkaTemplate;
    private final ProducerExceptionHandler producerExceptionHandler;

    /**
     * 새로운 KafkaCompensatableEventPublisher 인스턴스를 생성합니다.
     *
     * @param kafkaTemplate 메시지 전송에 사용될 KafkaTemplate
     * @param producerExceptionHandler 프로듀서 예외 처리를 위한 핸들러
     */
    public KafkaCompensatableEventPublisher(KafkaTemplate<String, CompensatableEvent<T>> kafkaTemplate, ProducerExceptionHandler producerExceptionHandler) {
        this.kafkaTemplate = kafkaTemplate;
        this.producerExceptionHandler = producerExceptionHandler;
    }

    /**
     * 보상 가능한 이벤트를 지정된 토픽으로 발행합니다.
     * 이벤트에는 사가 ID, 단계 이름, 페이로드 및 현재 타임스탬프가 포함됩니다.
     *
     * @param topic 이벤트를 발행할 Kafka 토픽
     * @param sagaId 현재 사가 트랜잭션의 고유 ID
     * @param stepName 현재 사가 단계의 이름 (보상 시 특정 단계를 식별하기 위함)
     * @param payload 이벤트와 함께 전송될 실제 데이터 페이로드
     */
    @Override
    public void publish(String topic, String sagaId, String stepName, T payload) {
        CompensatableEvent<T> event = new CompensatableEvent<>(sagaId, stepName, payload, LocalDateTime.now());
        kafkaTemplate.send(topic, event);
        // 비동기 전송이지만, 현재 구현에서는 콜백 핸들링이 없습니다.
        // 필요시 future.whenComplete를 사용하여 예외 처리를 추가할 수 있습니다.
    }
}