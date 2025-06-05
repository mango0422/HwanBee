package baas.account.grpc.server.exception;

public class ErrorMessages {
	public static final String ACCOUNT_NUMBER_REQUIRED = "계좌번호는 필수 입력값입니다";
	public static final String CURRENCY_CODE_REQUIRED = "통화 코드는 필수 입력값입니다";

	public static final String CURRENCY_NOT_SUPPORTED = "지원하지 않는 통화입니다";
	public static final String ACCOUNT_OWNERSHIP_CHECK_FAILED = "계좌 소유권 확인에 실패했습니다";
	public static final String USER_ID_REQUIRED = "사용자 ID는 필수 입력값입니다";

}
