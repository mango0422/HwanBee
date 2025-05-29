package baas.accountdomain.entity.fcy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import baas.accountdomain.entity.common.AccountStatus;
import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.entity.product.ProductType;

import baas.accountdomain.entity.product.Product;
import baas.common.domain.BaseTimeEntity;
import jakarta.persistence.Column;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 계좌 엔티티
 */
@Entity
@Getter
@Table(name = "fcy_accounts")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FcyAccount extends BaseTimeEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "fcy_account_id")
	private Long fcyAccountId;

	@Column(name = "account_number", nullable = false, unique = true, length = 20)
	private String accountNumber;

	@Column(name = "password", nullable = false, length = 128)
	private String password;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "account_name", nullable = false, length = 100)
	private String accountName;

	@Enumerated(EnumType.STRING)
	@Column(name = "currency_code", nullable = false, length = 3)
	private CurrencyCode currencyCode;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private AccountStatus status;

	@Column(name = "daily_transfer_limit", precision = 20, scale = 2)
	private BigDecimal dailyTransferLimit;

	@Column(name = "interest_rate", precision = 5, scale = 3)
	private BigDecimal interestRate;

	@Column(name = "product_code", length = 20)
	private String productCode;

	@Column(name = "balance", precision = 20, scale = 2)
	private BigDecimal balance;

	@Column(name = "balance_limit", precision = 20, scale = 2)
	private BigDecimal balanceLimit;

	@Column(name = "terminated_at")
	private LocalDateTime terminatedAt;

	@Column(name = "open_date")
	private LocalDate openDate;

	@Column(name = "maturity_date")
	private LocalDate maturityDate;

	@Column(name = "withdrawal_fee_rate", precision = 5, scale = 4)
	protected BigDecimal withdrawalFeeRate; // 수수료는 고정


	@Builder
	public FcyAccount(String accountNumber, String password, Long userId, String accountName,
		CurrencyCode currencyCode, AccountStatus status, BigDecimal dailyTransferLimit, BigDecimal interestRate,
		String productCode, BigDecimal balance, BigDecimal balanceLimit,
		LocalDateTime terminatedAt, LocalDate openDate, LocalDate maturityDate, BigDecimal withdrawalFeeRate) {
		this.accountNumber = accountNumber;
		this.password = password;
		this.userId = userId;
		this.accountName = accountName;
		this.currencyCode = currencyCode;
		this.status = status;
		this.dailyTransferLimit = dailyTransferLimit;
		this.interestRate = interestRate;
		this.productCode = productCode;
		this.balance = balance;
		this.balanceLimit = balanceLimit;
		this.terminatedAt = terminatedAt;
		this.openDate = openDate;
		this.maturityDate = maturityDate;
		this.withdrawalFeeRate = withdrawalFeeRate;
	}

	public void debit(BigDecimal amount) {
		if (amount.signum() < 0) {
			throw new IllegalArgumentException("출금액은 음수일 수 없습니다.");
		}
		if (this.balance.compareTo(amount) < 0) {
			throw new IllegalArgumentException("출금액은 음수일 수 없습니다.");
		}
		this.balance = this.balance.subtract(amount);
	}

	public void credit(BigDecimal amount) {
		if (amount.signum() < 0) {
			throw new IllegalArgumentException("입금액은 음수일 수 없습니다.");
		}
		this.balance = this.balance.add(amount);
	}


	/**
	 * 계좌 생성 시 상태 검증
	 */
	@PrePersist
	public void prePersist() {
		if (this.openDate == null) {
			this.openDate = LocalDate.now();
		}

		if (this.status == null) {
			this.status = AccountStatus.OPEN;
		}

		if (this.balance == null) {
			this.balance = BigDecimal.ZERO;
		}
	}

	/**
	 * 계좌 수수료 설정
	 * @param withdrawalFeeRate 수수료율
	 */
	public void setWithdrawalFeeRate(BigDecimal withdrawalFeeRate) {
		this.withdrawalFeeRate = withdrawalFeeRate;
	}

	/**
	 * 계좌가 해지 상태인지 확인
	 * @return 해지 상태 여부
	 */
	public boolean isClosed() {
		return status == AccountStatus.CLOSED;
	}

}
