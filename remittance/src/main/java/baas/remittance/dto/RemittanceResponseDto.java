package baas.remittance.dto;

import baas.remittance.entity.RemittanceTransaction;

public record RemittanceResponseDto(
        String transactionId,
        String transferredAt) {
    public static RemittanceResponseDto of(RemittanceTransaction tx) {
        return new RemittanceResponseDto(
                tx.getTransactionId(),
                tx.getUpdatedAt().toString()); // 혹은 별도로 ZonedDateTime 사용
    }
}
