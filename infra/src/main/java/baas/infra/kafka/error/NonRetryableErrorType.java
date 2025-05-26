package baas.infra.kafka.error;

import jakarta.validation.ConstraintViolationException;
import org.apache.kafka.common.errors.SerializationException;

/**
 * <p>Kafka 컨슈머 처리 중 <b>재시도(BackOff) 없이 즉시 실패</b>로 간주할
 * 예외 유형을 중앙집중적으로 관리하는 열거형입니다.</p>
 *
 * <p>infra 모듈은 {@link baas.infra.kafka.error.NonRetryableErrorType}에
 * 등재된 예외를 {@code DefaultErrorHandler#addNotRetryableExceptions(Class[])}
 * 로 등록하여, 발생 즉시 DLT 전송(또는 discard)하도록 합니다.</p>
 *
 * <p><b>확장 방법</b>: 새 예외를 이 enum에 추가하거나,
 * 애플리케이션 YML 프로퍼티(infra.kafka.consumer.not-retryable-exceptions)에
 * FQCN을 나열하여 동적 로딩할 수 있습니다.</p>
 */
public enum NonRetryableErrorType {

    /** JSON 역직렬화 실패 등 포맷 불일치 */
    SERIALIZATION(SerializationException.class, "역직렬화 실패"),

    /** Bean Validation (@Valid) 검증 실패 */
    VALIDATION(ConstraintViolationException.class, "DTO 검증 실패"),

    /** 비즈니스 규칙 위반(잘못된 상태) */
    ILLEGAL_STATE(IllegalStateException.class, "비즈니스 규칙 위반"),

    /** 잘못된 인자 */
    ILLEGAL_ARG(IllegalArgumentException.class, "잘못된 파라미터");

    private final Class<? extends Throwable> exceptionClass;
    private final String reason;

    NonRetryableErrorType(Class<? extends Throwable> exceptionClass, String reason) {
        this.exceptionClass = exceptionClass;
        this.reason = reason;
    }

    /**
    * 이 예외 유형에 해당하는 예외 클래스의 FQCN을 반환합니다.
    * @return 예외 클래스
    */
    public Class<? extends Throwable> getExceptionClass() {
        return exceptionClass;
    }

    /**
     * 사용자 친화적 실패 사유 메시지를 반환합니다.
     * @return 실패 사유 메시지
     */
    public String getReason() {
        return reason;
    }

    /**
     * 주어진 예외 객체를 열거형 값으로 변환합니다.
     *
     * @param ex 매핑할 예외
     * @return 일치하는 열거형이 없으면 {@code null}
     */
    public static NonRetryableErrorType from(Throwable ex) {
        for (NonRetryableErrorType t : values()) {
            if (t.exceptionClass.isAssignableFrom(ex.getClass())) {
                return t;
            }
        }
        return null;
    }
}
