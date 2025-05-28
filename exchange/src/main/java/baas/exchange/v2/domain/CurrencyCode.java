package baas.exchange.v2.domain;


import lombok.AllArgsConstructor;
import lombok.Getter;
@Getter
@AllArgsConstructor
public enum CurrencyCode {
    USD("미국"),
    JPY("일본"),
    THB("태국"),
    VND("베트남"),
    AUD("호주"),
    EUR("유로"),
    GBP("영국"),

    INR("인도");

    private final String value;

    public static CurrencyCode fromCode(String rawCode) {
        // 괄호 앞 부분만 추출 (예: "JPY(100)" -> "JPY")
        String cleaned = rawCode.split("\\(")[0].trim().toUpperCase();

        for (CurrencyCode c : values()) {
            if (c.name().equals(cleaned)) {
                return c;
            }
        }

        throw new IllegalArgumentException("Unknown currency code: " + rawCode);
    }
}

