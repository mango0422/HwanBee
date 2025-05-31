package baas.account.service.verification;

import java.time.LocalDateTime;

import baas.account.entity.VerificationStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class VerificationSession {
	private String transactionId;
	private String accountNumber;
	private String currencyCode;
	private String verificationCode;
	private VerificationStatus status;
	private LocalDateTime expirationTime;
	private int attemptCount;


	@Builder
	public VerificationSession(String transactionId, String accountNumber, String currencyCode, String verificationCode, LocalDateTime expirationTime) {
		this.transactionId = transactionId;
		this.accountNumber = accountNumber;
		this.currencyCode = currencyCode;
		this.verificationCode = verificationCode;
		this.expirationTime = expirationTime;
		this.status = VerificationStatus.PENDING; // 초기 상태는 PENDING
	}

	public void setStatus(VerificationStatus status) {
		this.status = status;
	}

	public void incrementAttemptCount() {
		this.attemptCount++;
		if (this.attemptCount >= 3) {
			this.status = VerificationStatus.FAILED; // 최대 시도 횟수 초과 시 FAILED로 상태 변경
		}
	}

}
