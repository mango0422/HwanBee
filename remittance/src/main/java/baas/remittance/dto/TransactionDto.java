package baas.remittance.dto;

import java.time.LocalDateTime;

public record TransactionDto(
        String transactionId,
        String fromAccountNumber,
        String toAccountNumber,
        Long amount,
        String currency,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
