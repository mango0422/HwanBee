package baas.infra.kafka.exception;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * {@link ProducerExceptionHandler}의 기본 구현체.
 * 다른 {@link ProducerExceptionHandler} 빈이 없을 경우에만 Spring 컨텍스트에 등록됩니다.
 * 메시지 발행 실패 시 로그를 기록하는 방식으로 예외를 처리합니다.
 */
@Component
@ConditionalOnMissingBean(ProducerExceptionHandler.class)
public class DefaultProducerExceptionHandler implements ProducerExceptionHandler {

    private final Logger log = LoggerFactory.getLogger(getClass()); // static import 대신 인스턴스 사용

    /**
     * Kafka 메시지 발행 중 발생한 예외를 로그로 기록합니다.
     *
     * @param topic 전송하려던 토픽
     * @param payload 발행하려던 메시지 객체
     * @param ex 발생한 예외
     */
    @Override
    public void handlePublishError(String topic, Object payload, Throwable ex) {
        log.error("[Kafka Publish Failed] topic={}, payload={}", topic, payload, ex);
    }
}