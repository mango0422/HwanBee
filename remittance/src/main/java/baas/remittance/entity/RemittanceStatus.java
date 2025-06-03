package baas.remittance.entity;

import lombok.Getter;

@Getter
public enum RemittanceStatus {
    PENDING("PENDING"), // 송금 요청
    WITHDRAWAL_PROCESSING("WITHDRAWAL_PROCESSING"), // 출금 처리 중
    WITHDRAWN("WITHDRAWN"), // 출금 완료
    DEPOSIT_PROCESSING("DEPOSIT_PROCESSING"), // 입금 처리 중
    DEPOSITED("DEPOSITED"), // 입금 완료
    SUCCESS("SUCCESS"), // 송금 성공
    FAILED("FAILED"), // 송금 실패
    COMPENSATION_PROCESSING("COMPENSATION_PROCESSING"), // 보상 처리 중
    COMPENSATED("COMPENSATED"); // 보상 완료

    private final String status;

    RemittanceStatus(String status) {
        this.status = status;
    }
}
