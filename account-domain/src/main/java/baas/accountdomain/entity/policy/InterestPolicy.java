package baas.accountdomain.entity.policy;

import java.math.BigDecimal;

import baas.accountdomain.entity.product.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 이율 정책 엔티티
 * 잔액 구간별, 통화 종류별 이율 정책 관리
 */
@Entity
@Table(name = "interest_policies")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InterestPolicy {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "policy_id")
	private Long policyId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id", insertable = false, updatable = false)
	private Product product;

	@Column(name = "currency_code", nullable = false, length = 3)
	private String currencyCode;

	@Column(name = "min_balance", nullable = false, precision = 20, scale = 2)
	private BigDecimal minBalance;

	@Column(name = "max_balance", precision = 20, scale = 2)
	private BigDecimal maxBalance;

	@Column(name = "base_rate", nullable = false, precision = 5, scale = 3)
	private BigDecimal baseRate;

	@Column(name = "bonus_rate", precision = 5, scale = 3)
	private BigDecimal bonusRate;




	/**
	 * 이율 정책 생성자
	 * @param product
	 * @param minBalance
	 * @param maxBalance
	 * @param baseRate
	 * @param bonusRate
	 * @param currencyCode
	 */
	@Builder
	public InterestPolicy(Product product, BigDecimal minBalance, BigDecimal maxBalance,
		BigDecimal baseRate, BigDecimal bonusRate, String currencyCode) {

		this.product = product;
		this.minBalance = minBalance;
		this.maxBalance = maxBalance;
		this.baseRate = baseRate;
		this.bonusRate = bonusRate;
		this.currencyCode = currencyCode;
	}

	/**
	 * 특정 잔액이 이 이율 정책의 적용 범위에 속하는지 확인
	 * @param balance 확인할 잔액
	 * @return 적용 여부
	 */
	public boolean isApplicable(BigDecimal balance) {
		boolean overMinBalance = balance.compareTo(minBalance) >= 0;

		// max_balance가 null이면 상한선 없음
		boolean underMaxBalance = (maxBalance == null) || balance.compareTo(maxBalance) < 0;

		return overMinBalance && underMaxBalance;
	}

	/**
	 * 총 이율 계산
	 * @return 총 이율
	 */
	public BigDecimal getTotalInterestRate() {
		return baseRate.add(bonusRate != null ? bonusRate : BigDecimal.ZERO);
	}
}
