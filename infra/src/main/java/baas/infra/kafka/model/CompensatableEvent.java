package baas.infra.kafka.model;

import java.time.LocalDateTime;

/**
 * 사가(Saga) 패턴에서 사용되는 보상 가능한 이벤트를 나타내는 레코드 클래스.
 * 이벤트의 고유 ID, 현재 사가 단계 이름, 실제 페이로드, 그리고 이벤트 발생 시각을 포함합니다.
 *
 * @param sagaId 사가 트랜잭션의 고유 ID
 * @param stepName 현재 사가 단계의 이름 (보상 로직에서 특정 단계를 식별하기 위함)
 * @param payload 이벤트와 함께 전송될 실제 데이터 페이로드
 * @param timestamp 이벤트가 생성된 시각
 * @param <T> 페이로드의 타입
 */
public record CompensatableEvent<T>(
        String sagaId,
        String stepName,
        T payload,
        LocalDateTime timestamp) {
}