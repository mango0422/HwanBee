package baas.accountdomain.entity.common;

import baas.accountdomain.global.exception.account.AccountTypeNotFoundException;

public enum AccountCurrencyType {
	// 계좌 유형
	KRW_ACCOUNT("원화 계좌"),
	FCY_ACCOUNT("외화 계좌");
	private final String description;
	AccountCurrencyType(String description) {
		this.description = description;
	}
	public String getDescription() {
		return description;
	}
	// String 값으로부터 Enum 값 조회
	public static AccountCurrencyType fromString(String value) {
		for (AccountCurrencyType type : AccountCurrencyType.values()) {
			if (type.name().equalsIgnoreCase(value)) {
				return type;
			}
		}
		throw new AccountTypeNotFoundException();
	}
}
