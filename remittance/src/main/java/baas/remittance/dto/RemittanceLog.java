package baas.remittance.dto;

import java.time.Instant;

import baas.remittance.entity.Currency;
import baas.remittance.entity.RemittanceStatus;

public record RemittanceLog(
                String transactionId,
                long amount,
                Currency currency,
                Instant timestamp,
                RemittanceStatus status // "SUCCESS" or "FAILURE"
) {
}
