package baas.withdrawal.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import baas.accountdomain.entity.common.CurrencyCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 출금 트랜잭션 엔티티
 * 송금 요청에 의한 출금 정보를 저장합니다.
 */
@Entity
@Table(name = "withdrawals")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Withdrawal extends BaseTimeEntity {

	/**
	 * 출금 ID
	 * 출금 서버에서 생성된 고유한 ID (ex: WIT-20231001-0001)
	 */
	@Id
	@Column(name = "withdrawal_id", length = 30)
	private String withdrawalId;

	/**
	 * 계좌번호 - 출금 대상 계좌의 고유 번호
	 */
	@Column(name = "account_number", length = 50, nullable = false)
	private String accountNumber;

	/**
	 * 출금 금액
	 * Proto의 amount와 매핑
	 */
	@Column(name = "amount", precision = 15, scale = 2, nullable = false)
	private BigDecimal amount;

	/**
	 * 통화 단위 (예: KRW, USD)
	 * Proto의 currency와 매핑
	 */
	@Enumerated(EnumType.STRING)
	@Column(name = "currency_code", nullable = false, length = 3)
	private CurrencyCode currencyCode;

	/**
	 * 출금 처리 상태
	 */
	@Column(name = "status", length = 20, nullable = false)
	@Enumerated(EnumType.STRING)
	private WithdrawalStatus status;

	/**
	 * 외부 트랜잭션 ID (idempotency key)
	 */
	@Column(name = "parent_transaction_id", length = 30)
	private String parentTransactionId;  // 상위 트랜잭션 ID (송금 서버의 TX-*)

	/**
	 * 출금 목적/사유
	 */
	@Column(name = "purpose", length = 100)
	private String purpose;

	/**
	 * 호출 시스템 식별자 (예: channel-service)
	 */
	@Column(name = "requester_system", length = 50)
	private String requesterSystem;


	/**
	 * 오류 메시지
	 */
	@Column(name = "error_message", length = 500)
	private String errorMessage;

	/**
	 * 요청 시간
	 */
	@Column(name = "request_datetime", nullable = false)
	private LocalDateTime requestDatetime;


	@Builder
	public Withdrawal(
		String withdrawalId,
		String accountNumber,
		BigDecimal amount,
		CurrencyCode currencyCode,
		WithdrawalStatus status,
		String parentTransactionId,
		String purpose,
		String requesterSystem,
		String errorMessage,
		LocalDateTime requestDatetime) {
		this.withdrawalId = withdrawalId;
		this.accountNumber = accountNumber;
		this.amount = amount;
		this.currencyCode = currencyCode;
		this.status = status;
		this.parentTransactionId = parentTransactionId;
		this.purpose = purpose;
		this.requesterSystem = requesterSystem;
		this.errorMessage = errorMessage;
		this.requestDatetime = requestDatetime;
	}




}
