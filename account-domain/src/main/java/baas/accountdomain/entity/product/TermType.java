package baas.accountdomain.entity.product;

public enum TermType {
	PRODUCT_DESCRIPTION("상품 설명"),
	USAGE_TERMS("이용 약관"),
	ILLEGAL_TRANSACTION_PROHIBITION("불법 거래 금지"),
	PRIVACY_POLICY("개인정보 처리 방침"),
	USER_AGREEMENT("이용자 동의"),
	MARKETING_AGREEMENT("마케팅 동의");
	private final String description;
	TermType(String description) {
		this.description = description;
	}
	public String getDescription() {
		return description;
	}

	//TODO
	public static TermType fromDescription(String description) {
		for (TermType termType : TermType.values()) {
			if (termType.getDescription().equals(description)) {
				return termType;
			}
		}
		throw new IllegalArgumentException("유효하지 않은 약관 유형입니다: " + description);
	}


}
