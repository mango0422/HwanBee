package baas.remittance.dto;

import lombok.Builder;

@Builder
public record RemittanceRequestDto(
        String transactionId,
        String fromAccountNumber,
        String toAccountNumber,
        Long amount,
        String currency,
        String description,
        String authType,
        boolean authVerified
) {}
