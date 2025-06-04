package baas.accountdomain.entity.common;

import baas.accountdomain.global.exception.currency.CurrencyNotSupportedException;

public enum CurrencyCode {
	KRW("KRW", "Korean Won"),
	USD("USD", "United States Dollar"),
	EUR("EUR", "Euro"),
	JPY("JPY", "Japanese Yen"),
	CNY("CNY", "Chinese Yuan"),
	VND("VND", "Vietnamese Dong"),
	INR("INR", "Indian Rupee");

	private final String code;
	private final String description;
	CurrencyCode(String code, String description) {
		this.code = code;
		this.description = description;
	}
	public String getCode() {
		return code;
	}
	public String getDescription() {
		return description;
	}
	public static CurrencyCode fromCode(String code) {
		for (CurrencyCode currency : CurrencyCode.values()) {
			if (currency.getCode().equalsIgnoreCase(code)) {
				return currency;
			}
		}
		throw new CurrencyNotSupportedException();
	}

	/**
	 * gRPC용 fromCode - IllegalArgumentException 발생
	 */
	public static CurrencyCode fromCodeForGrpc(String code){
		for (CurrencyCode currency : CurrencyCode.values()) {
			if (currency.getCode().equalsIgnoreCase(code)) {
				return currency;
			}
		}
		throw new IllegalArgumentException("지원하지 않는 통화 코드입니다");
	}

}
