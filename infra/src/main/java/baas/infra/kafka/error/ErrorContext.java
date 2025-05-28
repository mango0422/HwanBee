package baas.infra.kafka.error;

import org.apache.kafka.clients.consumer.ConsumerRecord;

/**
 * <p>Kafka 레코드 처리 실패 시 전파되는 <b>컨텍스트 정보 DTO</b>입니다.</p>
 *
 * @param topic     원본 토픽명
 * @param partition 파티션 번호
 * @param offset    오프셋
 * @param value     역직렬화된 메시지 객체(또는 raw bytes)
 * @param cause     실제 발생한 예외
 * @param type      {@link NonRetryableErrorType} 매핑 결과(없으면 {@code null})
 *
 * <p><b>주의:</b> {@code value}는 역직렬화 성공 시
 * 도메인 객체가 되지만, {@link org.apache.kafka.common.errors.SerializationException}
 * 처럼 역직렬화가 실패한 경우 {@code byte[]} 또는 {@code null}일 수 있습니다.
 * 구현체는 반드시 null-check / 타입 캐스팅을 확인해야 합니다.</p>
 */
public record ErrorContext(
        String topic,
        int partition,
        long offset,
        Object value,
        Throwable cause,
        NonRetryableErrorType type
) {
    /**
     * {@link ConsumerRecord}와 예외를 받아 {@link ErrorContext}를 생성합니다.
     *
     * @param record 실패한 레코드
     * @param cause  예외
     * @return ErrorContext 인스턴스
     */
    public static ErrorContext from(ConsumerRecord<?, ?> record, Throwable cause) {
        return new ErrorContext(
                record.topic(),
                record.partition(),
                record.offset(),
                record.value(),
                cause,
                NonRetryableErrorType.from((Exception) cause)
        );
    }
}
