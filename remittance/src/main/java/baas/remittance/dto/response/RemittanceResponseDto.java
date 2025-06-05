package baas.remittance.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RemittanceResponseDto(
        @JsonProperty("transaction_id") String transactionId,
        @JsonProperty("transferred_at") String transferredAt
) {
    /**
     * 정적 팩토리 메서드
     * @param transactionId 생성된 트랜잭션 ID
     * @param transferredAt 송금 일시(ISO-8601 문자열)
     */
    public static RemittanceResponseDto of(String transactionId, String transferredAt) {
        return new RemittanceResponseDto(transactionId, transferredAt);
    }
}