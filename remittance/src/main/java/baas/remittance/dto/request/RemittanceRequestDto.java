package baas.remittance.dto.request;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record RemittanceRequestDto(
        String transactionId,
        String fromAccountNumber,
        String toAccountNumber,
        BigDecimal amount,
        String currency,
        String description,
        String authType,
        boolean authVerified
) {}
