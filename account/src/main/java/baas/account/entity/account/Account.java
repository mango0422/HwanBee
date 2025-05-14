package baas.account.entity.account;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import baas.account.entity.product.Product;
import baas.account.entity.product.ProductType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 계좌 엔티티
 */
@Entity
@Getter
@Table(name = "account")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "account_currency_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Account {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "account_id")
	private Long accountId;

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

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@Column(name = "product_code", length = 20)
	private String productCode;

	@Enumerated(EnumType.STRING)
	@Column(name = "product_type", nullable = false, length = 20)
	private ProductType productType;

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

	/**
	 * 계좌 생성 시 필요한 필드 초기화용 생성자
	 * @param builder 계좌 빌더 객체
	 */
	protected Account(AccountBuilder<?> builder) {
		this.accountNumber = builder.accountNumber;
		this.password = builder.password;
		this.userId = builder.userId;
		this.accountName = builder.accountName;
		this.currencyCode = builder.currencyCode;
		this.status = builder.status != null ? builder.status : AccountStatus.OPEN;
		this.dailyTransferLimit = builder.dailyTransferLimit;
		this.interestRate = builder.interestRate;
		this.product = builder.product;
		this.productCode = builder.product.getProductCode();
		this.productType = builder.product.getProductType();
		this.balanceLimit = builder.balanceLimit;
		this.terminatedAt = builder.terminatedAt;
		this.openDate = builder.openDate;
		this.maturityDate = builder.maturityDate;
		this.balance = BigDecimal.ZERO;
	}

	protected Account(Account account) {
		this.accountNumber = account.accountNumber;
		this.password = account.password;
		this.userId = account.userId;
		this.accountName = account.accountName;
		this.currencyCode = account.currencyCode;
		this.status = account.status;
		this.dailyTransferLimit = account.dailyTransferLimit;
		this.interestRate = account.interestRate;
		this.product = account.product;
		this.productCode = account.productCode;
		this.productType = account.productType;
		this.balanceLimit = account.balanceLimit;
		this.terminatedAt = account.terminatedAt;
		this.openDate = account.openDate;
		this.maturityDate = account.maturityDate;
	}

	/**
	 * 계좌 빌더 추상 클래스
	 * 자식 클래스에서 확장하여 사용
	 * @param <T> 빌더가 생성할 계좌 타입
	 * @param <B> 빌더 타입
	 */
	public abstract static class AccountBuilder<B extends AccountBuilder<B>> {
		private String accountNumber;
		private String password;
		private Long userId;
		private String accountName;
		private CurrencyCode currencyCode;
		private AccountStatus status;
		private BigDecimal dailyTransferLimit;
		private BigDecimal interestRate;
		private Product product;
		private BigDecimal balanceLimit;
		private LocalDateTime terminatedAt;
		private LocalDate openDate;
		private LocalDate maturityDate;

		// 각 필드에 대한 setter 메서드들
		public B accountNumber(String accountNumber) {
			this.accountNumber = accountNumber;
			return self();
		}

		public B password(String password) {
			this.password = password;
			return self();
		}

		public B userId(Long userId) {
			this.userId = userId;
			return self();
		}

		public B accountName(String accountName) {
			this.accountName = accountName;
			return self();
		}

		public B currencyCode(CurrencyCode currencyCode) {
			this.currencyCode = currencyCode;
			return self();
		}

		public B status(AccountStatus status) {
			this.status = status;
			return self();
		}

		public B dailyTransferLimit(BigDecimal dailyTransferLimit) {
			this.dailyTransferLimit = dailyTransferLimit;
			return self();
		}

		public B interestRate(BigDecimal interestRate) {
			this.interestRate = interestRate;
			return self();
		}

		public B product(Product product) {
			this.product = product;
			return self();
		}

		public B balanceLimit(BigDecimal balanceLimit) {
			this.balanceLimit = balanceLimit;
			return self();
		}

		public B terminatedAt(LocalDateTime terminatedAt) {
			this.terminatedAt = terminatedAt;
			return self();
		}

		public B openDate(LocalDate openDate) {
			this.openDate = openDate;
			return self();
		}

		public B maturityDate(LocalDate maturityDate) {
			this.maturityDate = maturityDate;
			return self();
		}

		/**
		 * 자식 빌더 객체 반환을 위한 추상 메서드
		 * @return 자식 빌더 객체
		 */
		protected abstract B self();

		/**
		 * 계좌 객체 생성을 위한 추상 메서드
		 * @return 생성된 계좌 객체
		 */
		public abstract Account build();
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


	/** TODO
	 * 계좌가 활성 상태인지 확인
	 * @return 활성 상태 여부
	 */
	public boolean isActive() {
		return status == AccountStatus.OPEN;
	}

	/** TODO
	 * 계좌 상태 변경
	 * @param newStatus 새로운 상태
	 */
	public void changeStatus(AccountStatus newStatus) {
		this.status = newStatus;
	}

	/** TODO
	 * 계좌가 만기되었는지 확인
	 * @return 만기 여부
	 */
	public boolean isMatured() {
		if (maturityDate == null) {
			return false;
		}
		return LocalDate.now().isAfter(maturityDate) || LocalDate.now().isEqual(maturityDate);
	}

	/** TODO
	 * 계좌를 해지 상태로 변경
	 */
	public void close() {
		if (isClosed()) {
			throw new IllegalStateException("이미 해지된 계좌입니다.");
		}

		this.status = AccountStatus.CLOSED;
		this.terminatedAt = LocalDateTime.now();
	}

	/** TODO
	 * 계좌를 활성 상태로 변경
	 */
	public void unfreeze() {
		if (isClosed()) {
			throw new IllegalStateException("해지된 계좌는 활성화할 수 없습니다.");
		}

		this.status = AccountStatus.OPEN;
	}
}
