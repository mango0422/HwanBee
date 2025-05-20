package baas.infra.kafka;

import baas.infra.core.EventPublisher;
import baas.infra.kafka.exception.ProducerExceptionHandler;
import org.slf4j.Logger;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;


public class KafkaEventPublisher<T> implements EventPublisher<T> {
    private final Logger log = org.slf4j.LoggerFactory.getLogger(this.getClass());

    private final KafkaTemplate<String, T> kafkaTemplate;
    private final ProducerExceptionHandler producerExceptionHandler;

    public KafkaEventPublisher(KafkaTemplate<String, T> kafkaTemplate,
                               ProducerExceptionHandler producerExceptionHandler) {
        this.kafkaTemplate = kafkaTemplate;
        this.producerExceptionHandler = producerExceptionHandler;
    }

    @Override
    public void publish(String topic, T message) {
        CompletableFuture<SendResult<String, T>> future = kafkaTemplate.send(topic, message);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                // 전송 실패 시 공통 핸들러 호출
                producerExceptionHandler.handlePublishError(topic, message, ex);
            } else {
                // 전송 성공 시 로그
                log.debug("[Kafka] Sent to topic={} partition={} offset={}",
                        topic,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }

}
