package baas.accountdomain.entity.product;

import java.math.BigDecimal;

import baas.accountdomain.entity.common.CurrencyCode;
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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;


/**
 * 상품의 통화별 수수료 정보
 */
@Entity
@Table(
	name = "product_currency_fees",
	uniqueConstraints = @UniqueConstraint(
		columnNames = {"product_id", "currency_code"}
	)
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductCurrencyFee {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "product_currency_fee_id")
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@Enumerated(EnumType.STRING)
	@Column(name = "currency_code", nullable = false, length = 3)
	private CurrencyCode currencyCode;

	@Column(name = "withdrawal_fee_rate", nullable = false, precision = 5, scale = 4)
	private BigDecimal withdrawalFeeRate;

	@Builder
	public ProductCurrencyFee(Product product, CurrencyCode currencyCode, BigDecimal withdrawalFeeRate) {
		this.product = product;
		this.currencyCode = currencyCode;
		this.withdrawalFeeRate = withdrawalFeeRate;
	}
}
