package baas.remittance.global.exception;

import baas.common.ErrorReason;
import baas.common.error.BaseErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RemittanceErrorCode implements BaseErrorCode {

    /* ===== Validation / 도메인 ===== */
    DUPLICATE_TRANSACTION(409, "REMIT_409_1", "이미 처리된 transactionId 입니다."),
    INSUFFICIENT_BALANCE(409, "REMIT_409_2", "잔액이 부족합니다."),
    ACCOUNT_NOT_FOUND(404, "REMIT_404_1", "계좌를 찾을 수 없습니다."),

    /* ===== 외부 시스템 ===== */
    GRPC_WITHDRAW_ERROR(502, "REMIT_502_1", "withdraw gRPC 호출 실패"),
    GRPC_DEPOSIT_ERROR(502, "REMIT_502_2", "deposit gRPC 호출 실패"),
    KAFKA_PUBLISH_ERROR(503, "REMIT_503_1", "Kafka 발행 실패"),
    CACHE_OPERATION_ERROR(500, "REMIT_500_1", "Cache 연동 실패"),

    /* ===== 기타 ===== */
    UNKNOWN_SERVER_ERROR(500, "REMIT_500_0", "알 수 없는 서버 오류"),
    BAD_REQUEST(400, "REMIT_400_0", "잘못된 요청입니다.");

    private final int status;
    private final String code;
    private final String reason;

    @Override
    public ErrorReason getErrorReason() {
        return ErrorReason.of(status, code, reason);
    }
}
