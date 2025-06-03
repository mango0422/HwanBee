package baas.infra.common;

/** Saga 키 제공용 마커 인터페이스 */
public interface HasSagaId {
    /** 파티션 키로 쓸 고유 Saga ID */
    String sagaId();
}