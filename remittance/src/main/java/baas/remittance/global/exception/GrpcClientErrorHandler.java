package baas.remittance.global.exception;

import baas.remittance.global.exception.RemittanceException.*;
import io.grpc.StatusRuntimeException;


public final class GrpcClientErrorHandler {

    private GrpcClientErrorHandler() {}

    public static RemittanceException map(StatusRuntimeException sre, boolean isWithdraw) {
        switch (sre.getStatus().getCode()) {
            case NOT_FOUND      -> { return new AccountNotFoundException(); }
            case ALREADY_EXISTS -> { return new DuplicateTransactionException(); }
            case FAILED_PRECONDITION -> { return new InsufficientBalanceException(); }
            default -> {
                RemittanceErrorCode code =
                        isWithdraw ? RemittanceErrorCode.GRPC_WITHDRAW_ERROR
                                : RemittanceErrorCode.GRPC_DEPOSIT_ERROR;
                return new RemittanceException.GrpcRemoteException(code, sre);
            }
        }
    }
}
