package baas.deposit.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import baas.common.domain.BaseTimeEntity;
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
 * 입금 트랜잭션 엔티티
 * 송금 요청에 의한 입금 정보를 저장합니다.
 */
@Entity
@Table(name = "deposit")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Deposit extends BaseTimeEntity {

	/**
	 * 입금 ID
	 * 입금 서버에서 생성된 고유한 ID (ex: DEP-20231001-0001)
	 */
	@Id
	@Column(name = "deposit_id", length = 30)
	private String depositId;

	/**
	 * 계좌번호 - 입금 대상 계좌의 고유 번호
	 */
	@Column(name = "account_number", length = 50, nullable = false)
	private String accountNumber;

	/**
	 * 입금 금액
	 * Proto의 amount와 매핑
	 */
	@Column(name = "amount", precision = 15, scale = 2, nullable = false)
	private BigDecimal amount;

	/**
	 * 통화 단위 (예: KRW, USD)
	 * Proto의 currency와 매핑
	 */
	@Column(name = "currency", length = 3, nullable = false)
	private String currency;

	/**
	 * 입금 처리 상태
	 */
	@Column(name = "status", length = 20, nullable = false)
	@Enumerated(EnumType.STRING)
	private DepositStatus status;

	/**
	 * 외부 트랜잭션 ID (idempotency key)
	 */
	@Column(name = "parent_transaction_id", length = 30)
	private String parentTransactionId;  // 상위 트랜잭션 ID (송금 서버의 TX-*)

	/**
	 * 송금 출처 계좌번호
	 */
	@Column(name = "from_account_number", length = 50)
	private String fromAccountNumber;

	/**
	 * 입금 목적/사유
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
	public Deposit(
		String depositId,
		String accountNumber,
		BigDecimal amount,
		String currency,
		DepositStatus status,
		String parentTransactionId,
		String fromAccountNumber,
		String purpose,
		String requesterSystem,
		String errorMessage,
		LocalDateTime requestDatetime,
		LocalDateTime processedAt) {
		this.depositId = depositId;
		this.accountNumber = accountNumber;
		this.amount = amount;
		this.currency = currency;
		this.status = status;
		this.parentTransactionId = parentTransactionId;
		this.fromAccountNumber = fromAccountNumber;
		this.purpose = purpose;
		this.requesterSystem = requesterSystem;
		this.errorMessage = errorMessage;
		this.requestDatetime = requestDatetime;
	}




}
