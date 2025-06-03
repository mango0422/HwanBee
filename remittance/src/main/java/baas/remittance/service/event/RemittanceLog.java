package baas.remittance.service.event;

import java.math.BigDecimal;
import java.time.Instant;

import baas.remittance.entity.Currency;
import baas.remittance.entity.RemittanceStatus;

public record RemittanceLog(
                String transactionId,
                BigDecimal amount,
                Currency currency,
                Instant timestamp,
                RemittanceStatus status
) {
}
