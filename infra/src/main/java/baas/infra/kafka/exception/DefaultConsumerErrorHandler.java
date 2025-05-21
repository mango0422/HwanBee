package baas.infra.kafka.exception;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * {@link ConsumerErrorHandler}의 기본 구현체.
 * 다른 {@link ConsumerErrorHandler} 빈이 없을 경우에만 Spring 컨텍스트에 등록됩니다.
 * 소비 실패 시 로그를 기록하는 방식으로 예외를 처리합니다.
 */
@Component
@ConditionalOnMissingBean(ConsumerErrorHandler.class)
public class DefaultConsumerErrorHandler implements ConsumerErrorHandler {
    private final Logger log = LoggerFactory.getLogger(getClass());

    /**
     * Kafka 메시지 소비 중 발생한 예외를 로그로 기록합니다.
     *
     * @param topic 메시지를 소비하려던 토픽
     * @param payload 소비하려던 메시지 객체
     * @param ex 발생한 예외
     */
    @Override
    public void handleError(String topic, Object payload, Exception ex) {
        log.error("[Kafka Consume Failed] topic={}, payload={}", topic, payload, ex);
    }
}