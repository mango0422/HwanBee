package baas.deposit.entity;

public enum DepositStatus {
	//PENDING, SUCCESS, FAILED, COMPENSATED
	PENDING("대기"),
	SUCCESS("성공"),
	FAILED("실패"),
	COMPENSATED("보상");

	private final String description;
	DepositStatus(String description) {
		this.description = description;
	}
	public String getDescription() {
		return description;
	}
	public static DepositStatus fromDescription(String description) {
		for (DepositStatus status : DepositStatus.values()) {
			if (status.getDescription().equals(description)) {
				return status;
			}
		}
		throw new IllegalArgumentException("유효하지 않은 입금 상태입니다: " + description);
	}
}

