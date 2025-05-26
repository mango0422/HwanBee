package baas.infra.kafka;

import baas.infra.core.CompensatableEventPublisher;
import baas.infra.kafka.exception.ProducerExceptionHandler;
import baas.infra.kafka.model.CompensatableEvent; // CompensatableEvent 모델 클래스 import
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture; // 비동기 작업 처리를 위한 CompletableFuture import

/**
 * Kafka를 통해 보상 가능한 이벤트를 발행하는 구체적인 구현 클래스입니다.
 *
 * <p>이 클래스는 {@link CompensatableEventPublisher} 인터페이스를 구현하며,
 * 분산 트랜잭션의 사가(Saga) 패턴에서 특정 작업 단계의 실패에 대한 보상 로직을 트리거하기 위한
 * 보상 이벤트를 Apache Kafka로 발행하는 역할을 담당합니다.
 * 이벤트 발행 시 사용되는 {@link KafkaTemplate}의 값(value) 타입은 {@code Object}로 지정되어,
 * {@link org.springframework.kafka.support.serializer.JsonSerializer}를 통해 다양한 타입의 페이로드를
 * 유연하게 직렬화하고, 필요한 경우 타입 정보를 메시지 헤더에 포함시켜 컨슈머 측에서의 역직렬화를 용이하게 합니다.</p>
 *
 * <p>이벤트 발행은 비동기적으로 처리되며, 발행 성공 또는 실패 시 적절한 로깅 및 예외 처리가 수행됩니다.</p>
 *
 * @param <T> 발행할 이벤트의 페이로드 타입. 이 타입은 {@link CompensatableEvent}의 페이로드로 사용됩니다.
 * @see CompensatableEventPublisher
 * @see CompensatableEvent
 * @see KafkaTemplate
 * @see ProducerExceptionHandler
 */
public class KafkaCompensatableEventPublisher<T> implements CompensatableEventPublisher<T> {

    private final Logger log = LoggerFactory.getLogger(this.getClass()); // 로깅을 위한 SLF4J Logger
    // Kafka 메시지 발행을 위한 KafkaTemplate. 값 타입이 Object로 지정되어 다양한 페이로드 처리 가능
    private final KafkaTemplate<String, Object> kafkaTemplate;
    // 메시지 발행 실패 시 예외 처리를 담당하는 핸들러
    private final ProducerExceptionHandler producerExceptionHandler;

    /**
     * 새로운 {@code KafkaCompensatableEventPublisher} 인스턴스를 생성합니다.
     * 생성자를 통해 주입받는 {@link KafkaTemplate}의 값(value) 타입은 {@code KafkaTemplate<String, Object>}로,
     * 이는 다양한 타입의 페이로드를 가진 {@link CompensatableEvent}를 {@link org.springframework.kafka.support.serializer.JsonSerializer}를
     * 통해 효과적으로 처리하기 위함입니다.
     *
     * @param kafkaTemplate            메시지 전송에 사용될 {@link KafkaTemplate}. 값 타입이 {@code Object}로 지정된 인스턴스여야 합니다.
     * @param producerExceptionHandler 프로듀서에서 메시지 발행 중 예외 발생 시 이를 처리하기 위한 핸들러.
     */
    public KafkaCompensatableEventPublisher(KafkaTemplate<String, Object> kafkaTemplate, // KafkaTemplate 주입 (값 타입: Object)
                                            ProducerExceptionHandler producerExceptionHandler) { // 프로듀서 예외 핸들러 주입
        this.kafkaTemplate = kafkaTemplate;
        this.producerExceptionHandler = producerExceptionHandler;
    }

    /**
     * 지정된 Kafka 토픽으로 보상 가능한 이벤트를 비동기 방식으로 발행합니다.
     *
     * <p>이 메소드는 {@link CompensatableEvent} 객체를 생성하여 Kafka로 전송합니다. 이 객체에는
     * 사가 ID, 현재 사가 단계의 이름, 실제 이벤트 페이로드, 그리고 이벤트 생성 타임스탬프가 포함됩니다.
     * 메시지 전송은 {@link KafkaTemplate#send(String, Object)}를 통해 비동기적으로 이루어지며,
     * 전송 결과는 {@link CompletableFuture}를 통해 처리됩니다.</p>
     *
     * <p>전송 성공 시, 해당 이벤트의 토픽, 파티션, 오프셋 정보가 DEBUG 레벨로 로깅됩니다.
     * 전송 실패 시, {@link ProducerExceptionHandler#handlePublishError(String, Object, Throwable)} 메소드가 호출되어
     * 정의된 예외 처리 로직을 수행합니다.</p>
     *
     * @param topic    이벤트를 발행할 Kafka 토픽의 이름.
     * @param sagaId   현재 진행 중인 사가 트랜잭션의 고유 식별자. 보상 흐름을 추적하는 데 사용됩니다.
     * @param stepName 현재 사가 단계의 이름. 보상 로직이 어떤 단계를 대상으로 하는지 식별하는 데 사용됩니다.
     * @param payload  이벤트와 함께 전송될 실제 데이터 페이로드. 타입 {@code T}의 객체입니다.
     */
    @Override
    public void publish(String topic, String sagaId, String stepName, T payload) {
        // 보상 이벤트 객체 생성 (사가 ID, 단계명, 페이로드, 현재 시간 포함)
        CompensatableEvent<T> event = new CompensatableEvent<>(sagaId, stepName, payload, LocalDateTime.now());
        // KafkaTemplate을 사용하여 CompensatableEvent<T> 타입의 객체를 지정된 토픽으로 전송.
        // JsonSerializer가 객체를 JSON 문자열로 직렬화하며, 필요시 타입 정보를 포함할 수 있음.
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, event);

        // 비동기 전송 결과 처리
        future.whenComplete((result, ex) -> { // 전송 완료 시 콜백 (성공 또는 실패)
            if (ex != null) { // 전송 중 예외 발생 시
                // 정의된 프로듀서 예외 핸들러를 통해 오류 처리
                producerExceptionHandler.handlePublishError(topic, event, ex);
            } else { // 전송 성공 시
                // 성공 로그 기록 (토픽, 파티션, 오프셋 정보 포함)
                log.debug("[Kafka CompensatableEvent] Sent to topic={} partition={} offset={}",
                        topic,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}