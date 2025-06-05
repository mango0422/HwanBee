package baas.accountdomain.entity.common;

import java.time.Duration;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import baas.common.domain.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "verification_transactions")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VerificationTransaction extends BaseTimeEntity {

	@Id
	@Column(name = "transaction_id", length = 50)
	private String transactionId;

	@Column(name = "account_number", nullable = false, length = 20)
	private String accountNumber; // 정규화된 계좌번호

	@Enumerated(EnumType.STRING)
	@Column(name = "currency_code", nullable = false, length = 3)
	private CurrencyCode currencyCode;


	@Column(name = "verification_code", nullable = false, length = 10)
	private String verificationCode; // 3자리 인증번호 (암호화 저장)

	@Column(name = "status", nullable = false)
	@Enumerated(EnumType.STRING)
	private VerificationStatus status; // VERIFIED, FAILED, EXPIRED

	@Column(name = "attempt_count", nullable = false)
	private Integer attemptCount; // 시도 횟수

	@Column(name = "max_attempts", nullable = false)
	private Integer maxAttempts; // 최대 허용 시도 횟수


	@Column(name = "transfer_reference", length = 100)
	private String transferReference; // 송금 참조번호 (은행 거래번호)

	@Column(name = "transfer_memo", length = 200)
	private String transferMemo; // 송금 메모 ("인증번호: 123")


	// === 시간 정보 ===
	@Column(name = "created_at", nullable = false)
	private LocalDateTime requestAt; // 인증 요청 시점


	@Column(name = "verified_at")
	private LocalDateTime verifiedAt; // 인증 완료 시점

	@Column(name = "expired_at")
	private LocalDateTime expiredAt; // 만료 시점

	@Column(name = "transfer_completed_at")
	private LocalDateTime transferCompletedAt; // 송금 완료 시점

	// === 추가 메타데이터 ===
	@Column(name = "error_code", length = 20)
	private String errorCode; // 실패 시 에러 코드

	@Column(name = "error_message", length = 500)
	private String errorMessage; // 실패 사유


	@Builder
	public VerificationTransaction(String transactionId, String accountNumber, CurrencyCode currencyCode,
			String verificationCode, VerificationStatus status, Integer attemptCount, Integer maxAttempts,
			String transferReference, String transferMemo,
			LocalDateTime transferCompletedAt, String errorCode, String errorMessage, LocalDateTime expiredAt, LocalDateTime requestAt) {
		this.transactionId = transactionId;
		this.accountNumber = accountNumber;
		this.currencyCode = currencyCode;
		this.verificationCode = verificationCode;
		this.status = status;
		this.attemptCount = attemptCount;
		this.maxAttempts = maxAttempts;
		this.transferReference = transferReference;
		this.transferMemo = transferMemo;
		this.expiredAt = expiredAt;
		this.requestAt = requestAt;
		this.transferCompletedAt = transferCompletedAt;
		this.errorCode = errorCode;
		this.errorMessage = errorMessage;
		this.requestAt = LocalDateTime.now();
	}
	public boolean isSuccessful() {
		return VerificationStatus.VERIFIED.equals(this.status);
	}

	public boolean isExpired() {
		return this.expiredAt != null && LocalDateTime.now().isAfter(this.expiredAt);
	}

	public boolean canAttempt() {
		return this.attemptCount < this.maxAttempts && !isExpired() &&
			VerificationStatus.PENDING.equals(this.status);
	}

	public void incrementAttemptCount() {
		this.attemptCount++;
	}

	public void markAsVerified() {
		this.status = VerificationStatus.VERIFIED;
		this.verifiedAt = LocalDateTime.now();
	}

	public void markAsFailed(String errorCode, String errorMessage) {
		this.status = VerificationStatus.FAILED;
		this.errorCode = errorCode;
		this.errorMessage = errorMessage;
	}

	public void markAsExpired() {
		this.status = VerificationStatus.EXPIRED;
	}

	public void updateTransferInfo(String transferReference, String transferMemo, LocalDateTime completedAt) {
		this.transferReference = transferReference;
		this.transferMemo = transferMemo;
		this.transferCompletedAt = completedAt;
	}

	public Duration getProcessingDuration() {
		if (this.transferCompletedAt != null && this.getCreatedAt() != null) {
			return Duration.between(this.getCreatedAt(), this.transferCompletedAt);
		}
		return Duration.ZERO;
	}

	public void setExpiredAt(LocalDateTime localDateTime) {
		if (localDateTime != null) {
			this.expiredAt = localDateTime;
		}
		else {
			throw new IllegalArgumentException("만료 시간은 null이 될 수 없습니다.");
		}
	}

	public void setAttemptCount(int i) {
		if (i < 0) {
			throw new IllegalArgumentException("시도 횟수는 0 이상이어야 합니다.");
		}
		this.attemptCount = i;
	}
}
