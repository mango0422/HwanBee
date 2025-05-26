package baas.infra.kafka.exception;

import baas.infra.kafka.error.ErrorContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 기본 오류 핸들러: 로그만 기록하고 {@code false} 를 반환하여
 * infra 모듈이 후속 조치(DLT 또는 discard)를 계속 진행하도록 합니다.
 */
public class DefaultConsumerErrorHandler implements ConsumerErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(DefaultConsumerErrorHandler.class);

    /**
     * Kafka 메시지 소비 중 발생한 예외를 처리합니다.
     * 이 구현체는 오류 정보를 로깅하고 항상 {@code false}를 반환하여,
     * infra 모듈의 {@link org.springframework.kafka.listener.DefaultErrorHandler}가
     * DLT 전송 또는 메시지 폐기 등의 후속 조치를 수행하도록 합니다.
     *
     * @param ctx 실패 컨텍스트 (토픽・오프셋・페이로드・예외 등)
     * @return 항상 {@code false}를 반환하여 infra 모듈의 후속 처리를 유도합니다.
     */
    @Override
    public boolean handleError(ErrorContext ctx) {
        log.error("[INFRA] Non-retryable {} on {}-{}-{} : {} (reason={})",
                ctx.cause().getClass().getSimpleName(),
                ctx.topic(), ctx.partition(), ctx.offset(),
                ctx.cause().getMessage(),
                ctx.type() != null ? ctx.type().getReason() : "UNMAPPED");
        return false;
    }
}