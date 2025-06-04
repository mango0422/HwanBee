package baas.remittance.entity;

import baas.remittance.service.orchestration.StepEvent;

/** 송금 사가 상태 */
public enum RemittanceStatus {

    PENDING,                   // 사가 시작
    WITHDRAWAL_PROCESSING,
    WITHDRAWN,
    DEPOSIT_PROCESSING,
    DEPOSITED,
    SUCCESS,
    FAILED,
    COMPENSATION_PROCESSING,
    COMPENSATED;

    /** 상태별 다음 단계 계산 */
    public RemittanceStatus next(StepEvent ev) {
        return switch (this) {
            case PENDING ->          ev == StepEvent.WITHDRAW_REQUESTED ? WITHDRAWAL_PROCESSING : illegal(ev);
            case WITHDRAWAL_PROCESSING ->
                    ev == StepEvent.WITHDRAW_SUCCESS  ? WITHDRAWN             :
                            ev == StepEvent.SAGA_FAILED       ? FAILED               : illegal(ev);
            case WITHDRAWN ->         ev == StepEvent.DEPOSIT_REQUESTED  ? DEPOSIT_PROCESSING    : illegal(ev);
            case DEPOSIT_PROCESSING ->
                    ev == StepEvent.DEPOSIT_SUCCESS   ? DEPOSITED             :
                            ev == StepEvent.SAGA_FAILED       ? FAILED               : illegal(ev);
            case DEPOSITED ->         ev == StepEvent.SAGA_SUCCEEDED     ? SUCCESS               : illegal(ev);
            case FAILED ->            ev == StepEvent.COMPENSATE_STARTED ? COMPENSATION_PROCESSING : illegal(ev);
            case COMPENSATION_PROCESSING ->
                    ev == StepEvent.COMPENSATE_DONE   ? COMPENSATED           : illegal(ev);
            default -> illegal(ev);
        };
    }

    private static RemittanceStatus illegal(StepEvent ev) {
        throw new IllegalStateException("잘못된 상태 전이: " + ev);
    }
}
