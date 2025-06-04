package baas.withdrawal.grpc.exception;

public class ErrorMessages {
	public static final String ACCOUNT_NUMBER_REQUIRED = "계좌번호는 필수 입력값입니다";
	public static final String AMOUNT_MUST_BE_POSITIVE = "입금 금액은 0보다 커야 합니다";

	public static final String AMOUNT_MUST_BE_NOT_NULL = "입금 금액은 null일 수 없습니다.";
	public static final String AMOUNT_TOO_LARGE = "입금 금액이 너무 큽니다. 최대 금액은 999,999,999,999.99입니다";
	public static final String AMOUNT_TOO_PRECISE = "입금 금액이 너무 크거나 소수점 처리에 실패했습니다";
	public static final String CURRENCY_CODE_REQUIRED = "통화 코드는 필수 입력값입니다";
	public static final String TRANSACTION_ID_REQUIRED = "거래 ID는 필수 입력값입니다";
	public static final String INVALID_CURRENCY_FORMAT = "통화 코드 형식이 잘못되었습니다. 예: KRW, USD 등";
	public static final String ACCOUNT_UPDATE_FAILED = "계좌 잔액을 업데이트하는 데 실패했습니다";
	public static final String ACCOUNT_NOT_FOUND = "계좌를 찾을 수 없습니다";
	public static final String DEPOSIT_PROCESSING_FAILED = "입금 처리하는 데 오류가 발생했습니다";

	public static final String CURRENCY_NOT_SUPPORTED = "지원하지 않는 통화입니다";
}
