package baas.remittance.server.grpc.exception;

public class ErrorMessages {
	public static final String ACCOUNT_NUMBER_REQUIRED = "계좌번호는 필수 입력값입니다";
	public static final String CURRENCY_CODE_REQUIRED = "통화 코드는 필수 입력값입니다";
	public static final String AMOUNT_MUST_BE_NOT_NULL  = "금액은 필수 입력값입니다 ";

	public static final String CURRENCY_NOT_SUPPORTED = "지원하지 않는 통화입니다";
	public static final String TRANSACTION_ID_REQUIRED = "인증 거래 ID는 필수 입력값입니다";

	public static final String MEMO_REQUIRED = "메모는 필수 입력값입니다";
	public static final String AMOUNT_TOO_PRECISE = "금액이 너무 정밀합니다. 소수점 2자리까지만 허용됩니다";

	public static final String AMOUNT_MUST_BE_POSITIVE = "금액은 양수여야 합니다";
	public static final String AMOUNT_TOO_LARGE = "금액이 너무 큽니다";
	public static final String COMPLETED_TRANSATION_ID = "이미 처리된 거래 ID입니다";
	public static final String TRANSACTION_FALIED = "거래 처리에 실패했습니다";
	public static final String TRANSACTION_NOT_FOUND = "거래를 찾을 수 없습니다";

}
