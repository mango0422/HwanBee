package baas.exchange.v2.dto.response;

public record ExchangeResDto(
        String krwAccount,
        String fcyAccount
) {
    public static ExchangeResDto of (String krwAccount, String fcyAccount) {
        return new ExchangeResDto(krwAccount, fcyAccount);
    }

}
