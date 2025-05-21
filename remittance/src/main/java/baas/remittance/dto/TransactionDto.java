package baas.remittance.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionDto(
        String transactionId,
        String fromAccountNumber,
        String toAccountNumber,
        BigDecimal amount,
        String currency,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
