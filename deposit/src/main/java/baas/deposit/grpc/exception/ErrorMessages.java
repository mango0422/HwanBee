package baas.deposit.grpc.exception;

public class ErrorMessages {
	public static final String ACCOUNT_NUMBER_REQUIRED = "계좌번호는 필수 입력값입니다";
	public static final String AMOUNT_MUST_BE_POSITIVE = "입금 금액은 0보다 커야 합니다";
	public static final String CURRENCY_CODE_REQUIRED = "통화 코드는 필수 입력값입니다";
	public static final String TRANSACTION_ID_REQUIRED = "거래 ID는 필수 입력값입니다";
	public static final String INVALID_CURRENCY_FORMAT = "통화 코드 형식이 잘못되었습니다. 예: KRW, USD 등";
	public static final String ACCOUNT_UPDATE_FAILED = "계좌 잔액을 업데이트하는 데 실패했습니다";
	public static final String ACCOUNT_NOT_FOUND = "계좌를 찾을 수 없습니다";
}
