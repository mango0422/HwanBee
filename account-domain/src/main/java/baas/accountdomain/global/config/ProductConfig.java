package baas.accountdomain.global.config;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import baas.accountdomain.global.constants.ProductConstants;
import lombok.Getter;

/**
 * 상품 관련 설정값을 application.yml에서 관리하는 설정 클래스
 */
@Component
@Configuration
@Getter
public class ProductConfig {

	/**
	 * 상품 기본 최대 잔액
	 * 상품에 최대 잔액이 설정되지 않은 경우 사용되는 기본값
	 */
	@Value("${baas.product.default-max-balance:10000000}")
	private String defaultMaxBalanceString;

	/**
	 * 상품 기본 최소 잔액
	 * 상품에 최소 잔액이 설정되지 않은 경우 사용되는 기본값
	 */
	@Value("${baas.product.default-min-balance:0}")
	private String defaultMinBalanceString;

	/**
	 * 상품 기본 기준 이율
	 * 상품에 기준 이율이 설정되지 않은 경우 사용되는 기본값
	 */
	@Value("${baas.product.default-interest-rate:1.2}")
	private String defaultInterestRateString;

	/**
	 * 상품 기본 최대 이율
	 * 상품에 최대 이율이 설정되지 않은 경우 사용되는 기본값
	 */
	@Value("${baas.product.default-max-interest-rate:2.0}")
	private String defaultMaxInterestRateString;

	/**
	 * 기본 최대 잔액을 BigDecimal로 변환하여 반환
	 * 설정값이 유효하지 않은 경우 상수 클래스의 기본값 사용
	 */
	public BigDecimal getDefaultMaxBalance() {
		try {
			return new BigDecimal(defaultMaxBalanceString);
		} catch (NumberFormatException e) {
			return ProductConstants.DEFAULT_MAX_BALANCE;
		}
	}

	/**
	 * 기본 최소 잔액을 BigDecimal로 변환하여 반환
	 * 설정값이 유효하지 않은 경우 상수 클래스의 기본값 사용
	 */
	public BigDecimal getDefaultMinBalance() {
		try {
			return new BigDecimal(defaultMinBalanceString);
		} catch (NumberFormatException e) {
			return ProductConstants.DEFAULT_MIN_BALANCE;
		}
	}

	/**
	 * 기본 기준 이율을 BigDecimal로 변환하여 반환
	 * 설정값이 유효하지 않은 경우 상수 클래스의 기본값 사용
	 */
	public BigDecimal getDefaultInterestRate() {
		try {
			return new BigDecimal(defaultInterestRateString);
		} catch (NumberFormatException e) {
			return ProductConstants.DEFAULT_BASE_INTEREST_RATE;
		}
	}

	/**
	 * 최대 이율
	 */
	public BigDecimal getMaxAllowedRate() {
		try {
			return new BigDecimal(defaultMaxInterestRateString);
		} catch (NumberFormatException e) {
			return ProductConstants.DEFAULT_BASE_INTEREST_RATE;
		}
	}
}
