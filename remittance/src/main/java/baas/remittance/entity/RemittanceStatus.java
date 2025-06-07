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
            case PENDING ->
                ev == StepEvent.WITHDRAW_REQUESTED ? WITHDRAWAL_PROCESSING :
                    ev == StepEvent.DEPOSIT_REQUESTED  ? DEPOSIT_PROCESSING :    // 0원 송금용 추가
                        illegal(ev);
            case WITHDRAWAL_PROCESSING ->
                    ev == StepEvent.WITHDRAW_SUCCESS  ? WITHDRAWN             :
                            ev == StepEvent.SAGA_FAILED       ? FAILED               : illegal(ev);
            case WITHDRAWN ->         ev == StepEvent.DEPOSIT_REQUESTED  ? DEPOSIT_PROCESSING    : illegal(ev);
            case DEPOSIT_PROCESSING ->
                ev == StepEvent.DEPOSIT_SUCCESS   ? DEPOSITED             :
                    ev == StepEvent.SAGA_SUCCEEDED    ? SUCCESS               :  // 0원 송금용 추가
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

    /** 상태 전이 유효성 검사 */
    public boolean isValidTransition(RemittanceStatus nextStatus) {
        for(StepEvent ev : StepEvent.values()) {
            try {
                if (this.next(ev) == nextStatus) {
                    return true;
                }
            } catch (IllegalStateException e) {
                // 무시하고 다음 이벤트로 진행
            }
        }
        return false;
    }
}
