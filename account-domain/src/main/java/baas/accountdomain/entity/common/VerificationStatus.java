package baas.accountdomain.entity.common;

public enum VerificationStatus {
	//PENDING, VERIFIED, FAILED, EXPIRED

	PENDING("인증 대기 중"),
	VERIFIED("인증 완료"),
	FAILED("인증 실패"),
	EXPIRED("인증 만료");
	private final String description;
	VerificationStatus(String description) {
		this.description = description;
	}
	public String getDescription() {
		return description;
	}
	public static VerificationStatus fromString(String status) {
		for (VerificationStatus vs : VerificationStatus.values()) {
			if (vs.name().equalsIgnoreCase(status)) {
				return vs;
			}
		}
		throw new IllegalArgumentException("Unknown verification status: " + status);
	}

}
