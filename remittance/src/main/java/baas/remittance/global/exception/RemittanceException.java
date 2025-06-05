package baas.remittance.global.exception;

import baas.common.ErrorReason;
import lombok.Getter;

@Getter
public class RemittanceException extends RuntimeException {
    private final RemittanceErrorCode errorCode;

    public RemittanceException(RemittanceErrorCode code) {
        super(code.name());
        this.errorCode = code;
    }

    public RemittanceException(RemittanceErrorCode code, Throwable cause) {
        super(code.name(), cause);
        this.errorCode = code;
    }

    public ErrorReason getErrorReason() {
        return this.errorCode.getErrorReason();
    }

    // ────────── 하위 예외 ──────────

    public static class AccountNotFoundException extends RemittanceException {
        public AccountNotFoundException() {
            super(RemittanceErrorCode.ACCOUNT_NOT_FOUND);
        }
    }

    public static class CacheOperationException extends RemittanceException {
        public CacheOperationException(Throwable cause) {
            super(RemittanceErrorCode.CACHE_OPERATION_ERROR, cause);
        }
    }

    public static class DuplicateTransactionException extends RemittanceException {
        public DuplicateTransactionException() {
            super(RemittanceErrorCode.DUPLICATE_TRANSACTION);
        }
    }

    public static class GrpcRemoteException extends RemittanceException {
        public GrpcRemoteException(RemittanceErrorCode code, Throwable cause) {
            super(code, cause);
        }
    }

    public static class InsufficientBalanceException extends RemittanceException {
        public InsufficientBalanceException() {
            super(RemittanceErrorCode.INSUFFICIENT_BALANCE);
        }
    }

    public static class KafkaPublishException extends RemittanceException {
        public KafkaPublishException(Throwable cause) {
            super(RemittanceErrorCode.KAFKA_PUBLISH_ERROR, cause);
        }
    }

    public static class BadRequestException extends RemittanceException {
        public BadRequestException(String message) {
            super(RemittanceErrorCode.BAD_REQUEST, new IllegalArgumentException(message));
        }

        public BadRequestException(String message, Throwable cause) {
            super(RemittanceErrorCode.BAD_REQUEST, cause);
        }
    }
}
