package baas.remittance.dto;

import java.time.Instant;

public record RemittanceLog(
        String transactionId,
        long amount,
        String currency,
        Instant timestamp,
        String status        // "SUCCESS" or "FAILURE"
) {}
