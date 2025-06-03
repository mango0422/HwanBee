package baas.exchange.v2.dto.request;

import java.math.BigDecimal;

public record ExchangeReqDto(
        String krwAccount,
        String fcyAccount,
        BigDecimal krwAmount
) {}
