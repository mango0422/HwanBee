package baas.withdrawal.entity;

public enum WithdrawalStatus {
	//PENDING, SUCCESS, FAILED, COMPENSATED
	PENDING("대기"),
	SUCCESS("성공"),
	FAILED("실패"),
	COMPENSATED("보상");

	private final String description;
	WithdrawalStatus(String description) {
		this.description = description;
	}
	public String getDescription() {
		return description;
	}
	public static WithdrawalStatus fromDescription(String description) {
		for (WithdrawalStatus status : WithdrawalStatus.values()) {
			if (status.getDescription().equals(description)) {
				return status;
			}
		}
		throw new IllegalArgumentException("유효하지 않은 출금 상태입니다: " + description);
	}
}

