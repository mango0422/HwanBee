package baas.remittance;

import baas.remittance.global.exception.GrpcClientErrorHandler;
import baas.remittance.global.exception.RemittanceErrorCode;
import baas.remittance.global.exception.RemittanceException;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ▶ GrpcClientErrorHandler 테스트
 *
 * map(StatusRuntimeException, boolean) 메서드가
 *   - NOT_FOUND            → AccountNotFoundException
 *   - ALREADY_EXISTS       → DuplicateTransactionException
 *   - FAILED_PRECONDITION   → InsufficientBalanceException
 *   - 그 외(예: UNAVAILABLE) → GrpcRemoteException (with 적절한 RemittanceErrorCode)
 * 로 매핑하는지 검증합니다.
 */
@DisplayName("▶ GrpcClientErrorHandler 테스트")
class GrpcClientErrorHandlerTest {

    @Test
    @DisplayName("Status.NOT_FOUND 매핑 → AccountNotFoundException")
    void testNotFoundMapping() {
        StatusRuntimeException grpcEx = new StatusRuntimeException(
                Status.NOT_FOUND.withDescription("계좌 없음"));
        RemittanceException mapped = GrpcClientErrorHandler.map(grpcEx, true);
        assertInstanceOf(RemittanceException.AccountNotFoundException.class, mapped);
        assertEquals(RemittanceErrorCode.ACCOUNT_NOT_FOUND.name(), mapped.getMessage());
        assertEquals(404, mapped.getErrorReason().getStatus());
        assertEquals("REMIT_404_1", mapped.getErrorReason().getCode());
    }

    @Test
    @DisplayName("Status.ALREADY_EXISTS 매핑 → DuplicateTransactionException")
    void testAlreadyExistsMapping() {
        StatusRuntimeException grpcEx = new StatusRuntimeException(
                Status.ALREADY_EXISTS.withDescription("중복 트랜잭션"));
        RemittanceException mapped = GrpcClientErrorHandler.map(grpcEx, false);
        assertInstanceOf(RemittanceException.DuplicateTransactionException.class, mapped);
        assertEquals(RemittanceErrorCode.DUPLICATE_TRANSACTION.name(), mapped.getMessage());
        assertEquals(409, mapped.getErrorReason().getStatus());
        assertEquals("REMIT_409_1", mapped.getErrorReason().getCode());
    }

    @Test
    @DisplayName("Status.FAILED_PRECONDITION 매핑 → InsufficientBalanceException")
    void testFailedPreconditionMapping() {
        StatusRuntimeException grpcEx = new StatusRuntimeException(
                Status.FAILED_PRECONDITION.withDescription("잔액 부족"));
        RemittanceException mapped = GrpcClientErrorHandler.map(grpcEx, true);
        assertInstanceOf(RemittanceException.InsufficientBalanceException.class, mapped);
        assertEquals(RemittanceErrorCode.INSUFFICIENT_BALANCE.name(), mapped.getMessage());
        assertEquals(409, mapped.getErrorReason().getStatus());
        assertEquals("REMIT_409_2", mapped.getErrorReason().getCode());
    }

    @Test
    @DisplayName("Status.UNAVAILABLE 매핑 → GrpcRemoteException (isWithdraw=true)")
    void testUnavailableMapping_ForWithdraw() {
        StatusRuntimeException grpcEx = new StatusRuntimeException(
                Status.UNAVAILABLE.withDescription("서비스 불가"));
        RemittanceException mapped = GrpcClientErrorHandler.map(grpcEx, true);
        assertInstanceOf(RemittanceException.GrpcRemoteException.class, mapped);
        assertEquals(RemittanceErrorCode.GRPC_WITHDRAW_ERROR.name(), mapped.getMessage());
        assertEquals(502, mapped.getErrorReason().getStatus());
        assertEquals("REMIT_502_1", mapped.getErrorReason().getCode());
        assertSame(grpcEx, mapped.getCause());
    }

    @Test
    @DisplayName("Status.UNAVAILABLE 매핑 → GrpcRemoteException (isWithdraw=false)")
    void testUnavailableMapping_ForDeposit() {
        StatusRuntimeException grpcEx = new StatusRuntimeException(
                Status.UNAVAILABLE.withDescription("서비스 불가"));
        RemittanceException mapped = GrpcClientErrorHandler.map(grpcEx, false);
        assertInstanceOf(RemittanceException.GrpcRemoteException.class, mapped);
        assertEquals(RemittanceErrorCode.GRPC_DEPOSIT_ERROR.name(), mapped.getMessage());
        assertEquals(502, mapped.getErrorReason().getStatus());
        assertEquals("REMIT_502_2", mapped.getErrorReason().getCode());
        assertSame(grpcEx, mapped.getCause());
    }
}
