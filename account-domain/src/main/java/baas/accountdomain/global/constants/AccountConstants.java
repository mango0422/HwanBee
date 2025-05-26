package baas.accountdomain.global.constants;

import java.math.BigDecimal;

public class AccountConstants {
	/**
	 * 계좌번호 생성 시 KRW 계좌번호  -15
	 */
	public static final String KRW_SAVINGS_TYPE_CODE = "15";
	/**
	 * 계좌번호 생성 시 외화 계좌번호  -16
	 */
	public static final String MULTI_CURRENCY_SAVINGS_TYPE_CODE = "16";

	/**
	 * 원화 계좌 입출금 수수료
	 */
	public static final BigDecimal KRW_SAVINGS_FEE = BigDecimal.ZERO;


}
