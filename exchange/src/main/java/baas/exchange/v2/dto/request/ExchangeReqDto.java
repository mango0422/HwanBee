package baas.exchange.v2.dto.request;

import baas.accountdomain.entity.common.CurrencyCode;

import java.math.BigDecimal;

public record ExchangeReqDto(
        String krwAccount,
        String fcyAccount,
        BigDecimal krwAmount,
        CurrencyCode currencyCode
) {}
