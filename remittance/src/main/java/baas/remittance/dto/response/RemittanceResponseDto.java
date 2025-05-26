package baas.remittance.dto.response;

import baas.remittance.entity.RemittanceTransaction;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record RemittanceResponseDto(
        @JsonProperty("transaction_id") String transactionId,
        @JsonProperty("transferred_at") String transferredAt
) {
    public static RemittanceResponseDto of(RemittanceTransaction tx) {
        return RemittanceResponseDto.builder()
                .transactionId(tx.getTransactionId())
                .transferredAt(tx.getUpdatedAt().toString())
                .build();
    }
}
