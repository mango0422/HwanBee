package baas.remittance.service.event;

import java.math.BigDecimal;

public record RemittanceEvent(
        String sagaId,
        String stepName,
        String fromAccount,
        String toAccount,
        BigDecimal amount,
		String currency
) {}
