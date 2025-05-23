package baas.accountdomain.entity.product;

import baas.accountdomain.global.exception.account.AccountTypeNotFoundException;

/**
 * 계좌 유형을 나타내는 Enum 클래스
 */
public enum ProductType {
	KRW_SAVINGS("원화 입출금"),
	MULTI_CURRENCY_SAVINGS("외화 입출금");

	private final String description;

	ProductType(String description) {
		this.description = description;
	}

	public String getDescription() {
		return description;
	}

	// String 값으로부터 Enum 값 조회
	public static ProductType fromString(String value) {
		for (ProductType type : ProductType.values()) {
			if (type.name().equalsIgnoreCase(value)) {
				return type;
			}
		}
		throw new AccountTypeNotFoundException();
	}
}
