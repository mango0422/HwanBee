package baas.exchange.v2.dto;

import baas.exchange.v2.domain.EventType;
import lombok.Getter;


import java.math.BigDecimal;


public record ExchangeEvent(
        String sagaId,
        EventType type,
        String krwAccount,
        String fcyAccount,
        BigDecimal amount,
        int retryCount,
        BigDecimal fxRate
) {}
