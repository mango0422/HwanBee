/**
 * 이 패키지는 Kafka 메시지 소비 과정에서 발생할 수 있는 특정 오류 유형 및
 * 오류 관련 컨텍스트 정보를 정의하는 클래스들을 포함합니다.
 * <p>
 * 주요 클래스:
 * <ul>
 * <li>{@link baas.infra.kafka.error.ErrorContext}: Kafka 레코드 처리 실패 시 전파되는 컨텍스트 정보(DTO)를 나타냅니다.
 * 원본 토픽, 파티션, 오프셋, 메시지 값, 발생 예외, 그리고 매핑된 재시도 불가 오류 유형 등의 정보를 담습니다.</li>
 * <li>{@link baas.infra.kafka.error.NonRetryableErrorType}: Kafka 컨슈머 처리 중 재시도(BackOff) 없이
 * 즉시 실패로 간주할 예외 유형을 중앙집중적으로 관리하는 열거형입니다.
 * 예를 들어, 역직렬화 실패(SerializationException), 데이터 유효성 검증 실패(ConstraintViolationException) 등이
 * 여기에 해당될 수 있습니다.</li>
 * </ul>
 * 이 패키지의 클래스들은 Kafka 메시지 처리 실패 시 보다 상세하고 구조화된 오류 정보를 제공하여,
 * 오류 처리 로직(예: 로깅, 알림, DLT 전송 결정 등)을 구현하는 데 도움을 줍니다.
 *
 * @see baas.infra.kafka.config.KafkaConsumerConfig
 * @see baas.infra.kafka.exception.ConsumerErrorHandler
 */
package baas.infra.kafka.error;