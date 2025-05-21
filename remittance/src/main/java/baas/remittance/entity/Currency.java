package baas.remittance.entity;

import lombok.Getter;

@Getter
public enum Currency {
    KRW("KRW", "Korean Won"),
    USD("USD", "United States Dollar"),
    EUR("EUR", "Euro"),
    JYP("JPY", "Japanese Yen"),
    CNY("CNY", "Chinese Yuan"),
    VND("VND", "Vietnamese Dong"),
    INR("INR", "Indian Rupee");

    private final String code;
    private final String description;

    Currency(String code, String description) {
        this.code = code;
        this.description = description;
    }
}