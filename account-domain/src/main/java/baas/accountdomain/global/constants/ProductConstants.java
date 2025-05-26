package baas.accountdomain.global.constants;


import java.math.BigDecimal;

/**
 * 상품 관련 상수 클래스
 * 시스템에서 사용하는 상품 관련 상수값들을 중앙에서 관리합니다.
 */
public class ProductConstants {

	/**
	 * 상품 기본 최대 잔액 한도
	 * 상품에 최대 잔액이 설정되지 않은 경우 사용되는 기본값
	 */
	public static final BigDecimal DEFAULT_MAX_BALANCE = new BigDecimal("10000000");

	/**
	 * 상품 기본 최소 잔액 한도
	 * 상품에 최소 잔액이 설정되지 않은 경우 사용되는 기본값
	 */
	public static final BigDecimal DEFAULT_MIN_BALANCE = BigDecimal.ZERO;

	/**
	 * 상품 기본 기준 이율
	 * 상품에 기준 이율이 설정되지 않은 경우 사용되는 기본값 (1.2%)
	 */
	public static final BigDecimal DEFAULT_BASE_INTEREST_RATE = new BigDecimal("1.2");


	/**
	 * 상품 기본 최대 이율
	 * 상품에 최대 이율이 설정되지 않은 경우 사용되는 기본값 (2.0%)
	 */
	public static final BigDecimal DEFAULT_MAX_INTEREST_RATE = new BigDecimal("2.0");

	/*
	 * 상품 기본 수수료율
	 * 상품에 수수료율이 설정되지 않은 경우 사용되는 기본값 (1.0%)
	 */
	public static final BigDecimal DEFAULT_FEE_RATE = new BigDecimal("0.01");




}
