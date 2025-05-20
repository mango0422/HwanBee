package baas.remittance.entity;

public enum Currency {
    KRW("KRW", "Korean Won"),
    USD("USD", "United States Dollar"),
    EUR("EUR", "Euro"),
    JYP("JPY", "Japanese Yen"),
    CNY("CNY", "Chinese Yuan"),
    VND("VND", "Vietnamese Dong"),
    INR("INR", "Indian Rupee");

    private String code;
    private String description;

    Currency(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
