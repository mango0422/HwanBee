package baas.remittance.service.event;

import java.math.BigDecimal;

public record RemittanceEvent(
        String sagaId,
        String stepName,
        String sourceAccount,
        String targetAccount,
        BigDecimal amount
) {}
