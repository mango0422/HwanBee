package baas.remittance;

import baas.remittance.entity.RemittanceStatus;
import baas.remittance.service.orchestration.StepEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ▶ RemittanceStatus.next() 전이 매트릭스 검증
 */
@DisplayName("▶ RemittanceStatus.next() 전이 매트릭스 검증")
class RemittanceStatusTest {

    @Test
    @DisplayName("[정상] 상태 전이")
    void testValidTransition() {
        assertEquals(RemittanceStatus.WITHDRAWAL_PROCESSING,
                RemittanceStatus.PENDING.next(StepEvent.WITHDRAW_REQUESTED));
        assertEquals(RemittanceStatus.WITHDRAWN,
                RemittanceStatus.WITHDRAWAL_PROCESSING.next(StepEvent.WITHDRAW_SUCCESS));
        assertEquals(RemittanceStatus.FAILED,
                RemittanceStatus.WITHDRAWAL_PROCESSING.next(StepEvent.SAGA_FAILED));
        assertEquals(RemittanceStatus.DEPOSIT_PROCESSING,
                RemittanceStatus.WITHDRAWN.next(StepEvent.DEPOSIT_REQUESTED));
        assertEquals(RemittanceStatus.DEPOSITED,
                RemittanceStatus.DEPOSIT_PROCESSING.next(StepEvent.DEPOSIT_SUCCESS));
        assertEquals(RemittanceStatus.FAILED,
                RemittanceStatus.DEPOSIT_PROCESSING.next(StepEvent.SAGA_FAILED));
        assertEquals(RemittanceStatus.SUCCESS,
                RemittanceStatus.DEPOSITED.next(StepEvent.SAGA_SUCCEEDED));
        assertEquals(RemittanceStatus.COMPENSATION_PROCESSING,
                RemittanceStatus.FAILED.next(StepEvent.COMPENSATE_STARTED));
        assertEquals(RemittanceStatus.COMPENSATED,
                RemittanceStatus.COMPENSATION_PROCESSING.next(StepEvent.COMPENSATE_DONE));
    }

    @Test
    @DisplayName("[비정상] 잘못된 이벤트 조합은 IllegalStateException 발생")
    void testInvalidTransition() {
        assertThrows(IllegalStateException.class,
                () -> RemittanceStatus.PENDING.next(StepEvent.DEPOSIT_STARTED));
        assertThrows(IllegalStateException.class,
                () -> RemittanceStatus.WITHDRAWN.next(StepEvent.WITHDRAW_SUCCESS));
        assertThrows(IllegalStateException.class,
                () -> RemittanceStatus.DEPOSITED.next(StepEvent.WITHDRAW_REQUESTED));
        assertThrows(IllegalStateException.class,
                () -> RemittanceStatus.SUCCESS.next(StepEvent.WITHDRAW_REQUESTED));
        assertThrows(IllegalStateException.class,
                () -> RemittanceStatus.COMPENSATED.next(StepEvent.COMPENSATE_DONE));
    }
}