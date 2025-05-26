package baas.infra.kafka.exception;

import baas.infra.kafka.error.ErrorContext;

/**
 * <p>Kafka 컨슈머 실패를 <b>서비스 계층에 위임</b>하기 위한 콜백 인터페이스입니다.</p>
 *
 * <p>구현체는 실패 레코드를 Slack 알림, DB 저장, 재처리 Job 등록 등
 * 필요한 방식으로 처리하고, infra 모듈에 후속 조치가
 * 필요한지 여부를 반환합니다.</p>
 */
public interface ConsumerErrorHandler {

    /**
     * 실패 레코드를 처리합니다.
     *
     * @param ctx 실패 컨텍스트 (토픽・오프셋・페이로드・예외 등)
     * @return {@code true}  - 서비스가 오류를 완전히 소비했으므로
     *         infra 모듈이 DLT 전송·discard 등을 수행하지 않음<br>
     *         {@code false} - infra 기본 로직(DLT 또는 discard)을 계속 수행
     */
    boolean handleError(ErrorContext ctx);
}
