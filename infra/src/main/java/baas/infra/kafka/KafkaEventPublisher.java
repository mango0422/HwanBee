package baas.infra.kafka;

import baas.infra.core.EventPublisher;
import baas.infra.kafka.exception.ProducerExceptionHandler;
import org.slf4j.Logger;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka를 통해 일반 이벤트를 발행하는 구현체.
 * 이제 executeInTransaction을 사용하여,
 * 메시지를 보낼 때마다 카프카 트랜잭션이 열리도록 수정되었습니다.
 *
 * @param <T> 메시지 페이로드의 타입
 */
public class KafkaEventPublisher<T> implements EventPublisher<T> {
    private final Logger log = org.slf4j.LoggerFactory.getLogger(this.getClass());

    private final KafkaTemplate<String, Object> objectKafkaTemplate;
    private final ProducerExceptionHandler producerExceptionHandler;

    /**
     * 새로운 KafkaEventPublisher 인스턴스를 생성합니다.
     *
     * @param objectKafkaTemplate 메시지 전송에 사용될 KafkaTemplate
     * @param producerExceptionHandler 프로듀서 예외 처리를 위한 핸들러
     */
    public KafkaEventPublisher(KafkaTemplate<String, Object> objectKafkaTemplate,
                               ProducerExceptionHandler producerExceptionHandler) {
        this.objectKafkaTemplate = objectKafkaTemplate;
        this.producerExceptionHandler = producerExceptionHandler;
    }

    /**
     * 지정된 토픽으로 메시지를 발행합니다.
     * executeInTransaction 내부에서 send()를 호출하므로,
     * 카프카 트랜잭션이 실행됩니다.
     *
     * @param topic 메시지를 발행할 Kafka 토픽
     * @param message 발행할 메시지 객체
     */
    @Override
    public void publish(String topic, T message) {
        objectKafkaTemplate.executeInTransaction(template -> {
            CompletableFuture<SendResult<String, Object>> future = template.send(topic, message);

            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    // 전송 실패 시 공통 핸들러 호출
                    producerExceptionHandler.handlePublishError(topic, message, ex);
                } else {
                    // 전송 성공 시 로그 기록
                    log.debug("[Kafka] Sent to topic={} partition={} offset={}",
                            topic,
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                }
            });

            return null;
        });
    }
}
