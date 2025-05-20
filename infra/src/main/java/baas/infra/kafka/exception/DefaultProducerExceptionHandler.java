package baas.infra.kafka.exception;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import static org.apache.kafka.common.requests.FetchMetadata.log;

@Component
@ConditionalOnMissingBean(ProducerExceptionHandler.class)
public class DefaultProducerExceptionHandler implements ProducerExceptionHandler {

    @Override
    public void handlePublishError(String topic, Object payload, Throwable ex) {
        log.error("[Kafka Publish Failed] topic={}, payload={}", topic, payload, ex);
    }
}