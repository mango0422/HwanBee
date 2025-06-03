package baas.infra.kafka;

import baas.infra.core.CompensatableEventPublisher;
import baas.infra.kafka.exception.ProducerExceptionHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * <p>
 * Kafka를 통해 보상 가능한 이벤트를 직접 DTO 형태로 발행하는 구현 클래스입니다.
 * 사가(Saga) 패턴 등 분산 트랜잭션에서 각 단계의 보상 이벤트를 Kafka로 전송할 때 사용합니다.
 * </p>
 *
 * <ul>
 *   <li>이 구현체는 페이로드 객체(예: RemittanceCompensateEventDto)에 {@code timestamp} 필드를 자동으로 주입합니다.
 *       (발행 시점에 값이 없다면 현재 시각을 할당)</li>
 *   <li>메시지 발행 실패 시 정의된 {@link ProducerExceptionHandler}를 통해 예외를 처리하며,
 *       timestamp 필드 주입 과정에서 발생하는 예외도 WARN 레벨로 로깅합니다.</li>
 *   <li>{@link KafkaTemplate}의 value 타입은 {@code Object}로 설정되어 있으므로,
 *       다양한 DTO 타입을 유연하게 처리할 수 있습니다.</li>
 *   <li><b>성능 최적화를 위해 클래스별로 'timestamp' 필드 리플렉션 결과를 캐싱합니다.</b></li>
 * </ul>
 *
 * @param <T> 발행할 이벤트 페이로드의 타입 (DTO).
 * @see CompensatableEventPublisher
 * @see KafkaTemplate
 * @see ProducerExceptionHandler
 */
public class KafkaCompensatableEventPublisher<T> implements CompensatableEventPublisher<T> {

    private final Logger log = LoggerFactory.getLogger(this.getClass());
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ProducerExceptionHandler producerExceptionHandler;
    private static final ConcurrentHashMap<Class<?>, Field> fieldCache = new ConcurrentHashMap<>();


    /**
     * @param kafkaTemplate            메시지 전송에 사용될 KafkaTemplate (value 타입: Object)
     * @param producerExceptionHandler 메시지 발행 중 예외 처리 핸들러
     */
    public KafkaCompensatableEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                                            ProducerExceptionHandler producerExceptionHandler) {
        this.kafkaTemplate = kafkaTemplate;
        this.producerExceptionHandler = producerExceptionHandler;
    }

    /**
     * 지정된 Kafka 토픽으로 보상 가능한 이벤트(DTO)를 비동기 발행합니다.
     * <p>
     * 발행 전, payload에 'timestamp' 필드가 존재하고 값이 비어 있으면 현재 시각(LocalDateTime.now())을 자동 할당합니다.
     * 전송 결과는 비동기 콜백으로 처리되며, 성공/실패 여부에 따라 로그 및 예외처리를 수행합니다.
     * </p>
     *
     * @param topic   이벤트를 발행할 Kafka 토픽명
     * @param payload 발행할 이벤트 페이로드(DTO 객체)
     */
    @Override
    public void publish(String topic, T payload) {
        injectTimestamp(payload);

        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, payload);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                producerExceptionHandler.handlePublishError(topic, payload, ex);
            } else if (result != null) {
                log.debug("[KafkaCompensatableEvent] Sent to topic={} partition={} offset={}",
                        topic,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }

    /**
     * payload에 'timestamp' 필드가 있으면 자동으로 현재 시각을 할당합니다.
     * <p>
     * - 클래스별로 'timestamp' 필드의 리플렉션 결과를 캐시하여 반복 비용을 줄입니다.
     * - 필드가 존재하지 않거나 예외 발생 시 WARN 또는 DEBUG 레벨로 로깅합니다.
     * </p>
     */

    private void injectTimestamp(T payload) {
        Class<?> clazz = payload.getClass();
        // 캐시에서 찾거나, 없으면 새로 리플렉션 -> 캐시
        Field field = fieldCache.computeIfAbsent(clazz, c -> {
            try {
                Field f = c.getDeclaredField("timestamp");
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                log.debug("[KafkaCompensatableEventPublisher] '{}에 'timestamp' 필드가 없어 자동 할당을 생략합니다: type={}", clazz.getName(), clazz.getName());
                return null;
            }
        });
        if (field != null){
            try {
                Object value = field.get(payload);
                if (value == null){
                    field.set(payload, LocalDateTime.now());
                }
            } catch (IllegalAccessException e) {
                log.warn("[KafkaCompensatableEventPublisher] timestamp 자동 세팅 실패: 접근 불가: type={}", clazz.getName(), e);
            } catch (Exception e) {
                log.warn("[KafkaCompensatableEventPublisher] timestamp 자동 세팅 중 예외 발생: type={}", clazz.getName(), e);
            }
        }
    }
}
