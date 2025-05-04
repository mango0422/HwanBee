package baas.account.entity.product;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import baas.account.entity.account.Account;
import baas.account.entity.account.CurrencyCode;
import baas.account.global.constants.ProductConstants;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 금융 상품 엔티티
 */
@Entity
@Table(name = "product")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "product_id")
	private Long productId;

	@Column(name = "name", nullable = false, length = 100)
	private String name;

	@Column(name = "description", columnDefinition = "TEXT")
	private String description;

	@Enumerated(EnumType.STRING)
	@Column(name = "product_type", nullable = false, length = 20)
	private ProductType productType;

	@Column(name = "base_interest_rate", nullable = false, precision = 5, scale = 3)
	private BigDecimal baseInterestRate;

	@Column(name = "min_balance", precision = 20, scale = 2)
	private BigDecimal minBalance;

	@Column(name = "max_balance", precision = 20, scale = 2)
	private BigDecimal maxBalance;

	@Column(name = "term_months")
	private Integer termMonths;

	@Column(name = "product_code", nullable = false, length = 20, unique = true)
	private String productCode;


	@Column(name = "is_active")
	private Boolean isActive = true;

	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
	private List<Account> accounts = new ArrayList<>();

	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ProductTerm> productTerms = new ArrayList<>();

	@ElementCollection
	@CollectionTable(
		name = "product_supported_currencies",
		joinColumns = @JoinColumn(name = "product_id")
	)
	@Enumerated(EnumType.STRING)
	@Column(name = "currency_code")
	private List<CurrencyCode> supportedCurrencies = new ArrayList<>();

	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ProductCurrencyFee> currencyFees = new ArrayList<>();

	@Column(name = "default_withdrawal_fee_rate", precision = 5, scale = 4)
	private BigDecimal defaultWithdrawalFeeRate;


	/**
	 * 상품 엔티티 생성자
	 * @param name 상품 이름
	 * @param description 상품 설명
	 * @param productType 상품 유형
	 * @param baseInterestRate 기본 이자율
	 * @param minBalance 최소 잔액
	 * @param maxBalance 최대 잔액
	 * @param termMonths 상품 기간 (개월)
	 * @param isActive 상품 활성화 여부
	 * @param productCode 상품 코드
	 * @param supportedCurrencies 지원하는 통화 목록
	 * @param defaultWithdrawalFeeRate 기본 수수료율
	 * @param currencyFees 통화별 수수료 목록
	 */
	@Builder
	public Product(String name, String description, ProductType productType, BigDecimal baseInterestRate,
		BigDecimal minBalance, BigDecimal maxBalance, Integer termMonths,
		Boolean isActive, String productCode, List<CurrencyCode> supportedCurrencies,
		BigDecimal defaultWithdrawalFeeRate, List<ProductCurrencyFee> currencyFees) {

		this.name = name;
		this.description = description;
		this.productType = productType;
		this.baseInterestRate = baseInterestRate;
		this.minBalance = minBalance;
		this.maxBalance = maxBalance;
		this.termMonths = termMonths;
		this.productCode = productCode;
		this.isActive = isActive;
		this.defaultWithdrawalFeeRate = defaultWithdrawalFeeRate != null ?
			defaultWithdrawalFeeRate : ProductConstants.DEFAULT_FEE_RATE;

		if (supportedCurrencies != null) {
			this.supportedCurrencies = supportedCurrencies;
		}
		if (currencyFees != null) {
			this.currencyFees = currencyFees;
		}
	}

	/**
	 * 특정 통화에 대한 수수료율 조회
	 * @param currencyCode 통화 코드
	 * @return 수수료율 (해당 통화에 대한 수수료가 없으면 기본 수수료율 반환)
	 */
	public BigDecimal getFeeRateForCurrency(CurrencyCode currencyCode) {
		return currencyFees.stream()
			.filter(fee -> fee.getCurrencyCode() == currencyCode)
			.map(ProductCurrencyFee::getWithdrawalFeeRate)
			.findFirst()
			.orElse(defaultWithdrawalFeeRate);
	}

	/**
	 * 상품이 지원하는 통화인지 확인
	 * @param currencyCode
	 * @return
	 */
	public boolean supportsCurrency(CurrencyCode currencyCode) {
		return supportedCurrencies.contains(currencyCode);
	}


	/**
	 * 상품이 활성 상태인지 확인
	 * @return 활성 상태 여부
	 */
	public boolean isActive() {
		return Boolean.TRUE.equals(this.isActive);
	}

	/**
	 * 상품에 최소 잔액 요구사항이 있는지 확인
	 * @return 최소 잔액 요구사항 존재 여부
	 */
	public boolean hasMinBalanceRequirement() {
		return this.minBalance != null && this.minBalance.compareTo(BigDecimal.ZERO) > 0;
	}

	/**
	 * 상품에 최대 잔액 한도가 있는지 확인
	 * @return 최대 잔액 한도 존재 여부
	 */
	public boolean hasMaxBalanceLimit() {
		return this.maxBalance != null;
	}

	/**
	 * 상품이 기간 한정 상품인지 확인
	 * @return 기간 한정 상품 여부
	 */
	public boolean isTermLimited() {
		return this.termMonths != null && this.termMonths > 0;
	}


	/**
	 * 계좌 종류가 유효한지 확인하는 검증 메서드
	 * @return 계좌 종류 유효 여부
	 */
	@PrePersist
	@PreUpdate
	public void validateAccountType() {
		if (this.productType != null) {
			for (ProductType type : ProductType.values()) {
				if (type.name().equals(this.productType.name())) {
					return;
				}
			}
			throw new IllegalArgumentException("Invalid account type: " + this.productType);
		} else {
			throw new IllegalArgumentException("Account type cannot be null");
		}
	}

	/**
	 * 통화별 수수료 추가
	 */
	public void addCurrencyFee(CurrencyCode currencyCode, BigDecimal feeRate) {
		ProductCurrencyFee fee = ProductCurrencyFee.builder()
			.product(this)
			.currencyCode(currencyCode)
			.withdrawalFeeRate(feeRate)
			.build();
		this.currencyFees.add(fee);
	}


	public boolean isKRWSavingsAccount() {
		return this.productType == ProductType.KRW_SAVINGS;
	}

	public boolean isMultiCurrencySavingsAccount() {
		return this.productType == ProductType.MULTI_CURRENCY_SAVINGS;
	}
}
