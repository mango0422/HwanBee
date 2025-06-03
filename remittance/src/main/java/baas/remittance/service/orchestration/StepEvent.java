package baas.remittance.service.orchestration;

public enum StepEvent {
    WITHDRAW_REQUESTED,
    WITHDRAW_SUCCESS,
    DEPOSIT_REQUESTED,
    DEPOSIT_SUCCESS,
    SAGA_SUCCEEDED,
    SAGA_FAILED,
    COMPENSATE_STARTED,
    COMPENSATE_DONE
}
