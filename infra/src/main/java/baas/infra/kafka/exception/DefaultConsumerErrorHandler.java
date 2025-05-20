package baas.infra.kafka.exception;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
@ConditionalOnMissingBean(ConsumerErrorHandler.class)
public class DefaultConsumerErrorHandler implements ConsumerErrorHandler {
    private final Logger log = LoggerFactory.getLogger(getClass());

    @Override
    public void handleError(String topic, Object payload, Exception ex) {
        log.error("[Kafka Consume Failed] topic={}, payload={}", topic, payload, ex);
    }
}