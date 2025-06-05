package baas.remittance.entity;

import baas.remittance.server.grpc.exception.ErrorMessages;
import lombok.Getter;

@Getter
public enum Currency {
    KRW("KRW", "Korean Won", 0, "₩"),
    USD("USD", "United States Dollar", 2, "$"),
    EUR("EUR", "Euro", 2, "€"),
    JPY("JPY", "Japanese Yen", 0, "¥"),
    CNY("CNY", "Chinese Yuan", 2, "¥"),
    VND("VND", "Vietnamese Dong", 0, "₫"),
    INR("INR", "Indian Rupee", 2, "₹");

    private final String code;
    private final String description;
    private final int scale;       // 소수점 자리수
    private final String symbol;   // 통화 기호

    Currency(String code, String description, int scale, String symbol) {
        this.code = code;
        this.description = description;
        this.scale = scale;
        this.symbol = symbol;
    }


    public static Currency fromCodeForGrpc(String code){
        for (Currency currency : Currency.values()) {
            if (currency.getCode().equalsIgnoreCase(code)) {
                return currency;
            }
        }
        throw new IllegalArgumentException(ErrorMessages.CURRENCY_NOT_SUPPORTED);
    }
}
