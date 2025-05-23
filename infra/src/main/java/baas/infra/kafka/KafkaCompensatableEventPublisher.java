package baas.infra.kafka;

import baas.infra.core.CompensatableEventPublisher;
import baas.infra.kafka.exception.ProducerExceptionHandler;
import baas.infra.kafka.model.CompensatableEvent; //
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture; //

/**
 * Kafka를 통해 보상 가능한 이벤트를 발행하는 구현체입니다.
 *
 * <p>이 클래스는 {@link CompensatableEventPublisher} 인터페이스를 구현하며,
 * 사가(Saga) 패턴에서 보상 트랜잭션 이벤트를 Kafka로 발행하는 데 사용됩니다.
 * {@link KafkaTemplate}의 타입을 {@code KafkaTemplate<String, Object>}로 변경하여
 * 다양한 페이로드 타입을 보다 유연하게 처리하고, {@link org.springframework.kafka.support.serializer.JsonSerializer}의
 * 타입 정보 처리 기능을 활용합니다.
 *
 * @param <T> 발행할 이벤트의 페이로드 타입
 */
public class KafkaCompensatableEventPublisher<T> implements CompensatableEventPublisher<T> {

    private final Logger log = LoggerFactory.getLogger(this.getClass()); //
    // 타입 변경: KafkaTemplate<String, CompensatableEvent<T>> -> KafkaTemplate<String, Object>
    private final KafkaTemplate<String, Object> kafkaTemplate; //
    private final ProducerExceptionHandler producerExceptionHandler; //

    /**
     * 새로운 KafkaCompensatableEventPublisher 인스턴스를 생성합니다.
     * 주입받는 {@link KafkaTemplate}의 타입이 {@code KafkaTemplate<String, Object>}로 변경되었습니다.
     *
     * @param kafkaTemplate            메시지 전송에 사용될 KafkaTemplate (타입 변경됨)
     * @param producerExceptionHandler 프로듀서 예외 처리를 위한 핸들러
     */
    public KafkaCompensatableEventPublisher(KafkaTemplate<String, Object> kafkaTemplate, //
                                            ProducerExceptionHandler producerExceptionHandler) {
        this.kafkaTemplate = kafkaTemplate; //
        this.producerExceptionHandler = producerExceptionHandler; //
    }

    /**
     * 지정된 Kafka 토픽으로 보상 가능한 이벤트를 비동기 방식으로 발행합니다.
     *
     * <p>발행된 이벤트에는 사가 ID, 단계 이름, 페이로드, 타임스탬프가 포함됩니다.
     * 전송 성공 시 로그가 출력되며, 실패 시 {@link ProducerExceptionHandler}를 통해 예외가 처리됩니다.
     *
     * @param topic    이벤트를 발행할 Kafka 토픽 이름
     * @param sagaId   현재 사가 트랜잭션의 고유 식별자
     * @param stepName 사가 단계 이름 (보상 단계를 식별하기 위함)
     * @param payload  전송할 이벤트의 페이로드 데이터
     */
    @Override
    public void publish(String topic, String sagaId, String stepName, T payload) {
        CompensatableEvent<T> event = new CompensatableEvent<>(sagaId, stepName, payload, LocalDateTime.now()); //
        // KafkaTemplate<String, Object>를 사용하여 CompensatableEvent<T> 타입의 객체를 전송합니다.
        // JsonSerializer가 타입 정보를 포함하여 직렬화합니다.
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, event); //

        future.whenComplete((result, ex) -> { //
            if (ex != null) { //
                // 전송 실패 시 공통 핸들러 호출
                producerExceptionHandler.handlePublishError(topic, event, ex); //
            } else { //
                // 전송 성공 시 로그 기록
                log.debug("[Kafka CompensatableEvent] Sent to topic={} partition={} offset={}", //
                        topic,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset()); //
            }
        });
    }
}