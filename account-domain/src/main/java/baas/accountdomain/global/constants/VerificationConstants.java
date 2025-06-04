package baas.accountdomain.global.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 인증 관련 상수 클래스
 * <p>
 * 인증 과정에서 사용되는 메시지와 오류 코드를 정의합니다.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class VerificationConstants {

	// 성공 메시지
	public static final String VERIFICATION_SUCCESS = "인증에 성공했습니다.";
	public static final String ALREADY_VERIFIED = "이미 인증이 완료되었습니다.";

	// 실패 메시지
	public static final String TRANSACTION_NOT_FOUND = "거래를 찾을 수 없습니다.";
	public static final String ACCOUNT_OWNERSHIP_MISMATCH = "본인 소유 계좌가 아닙니다.";
	public static final String VERIFICATION_EXPIRED = "인증 시간이 만료되었습니다. 다시 시도해 주세요.";
	public static final String MAX_ATTEMPTS_EXCEEDED = "최대 시도 횟수를 초과했습니다. 다시 시도해 주세요.";
	public static final String VERIFICATION_CODE_MISMATCH = "인증코드가 일치하지 않습니다. (남은 시도: %d회)";
	public static final String ACCOUNT_INFO_NOT_FOUND = "계좌 정보를 찾을 수 없습니다.";
	public static final String UNEXPECTED_ERROR = "인증 확인 중 오류가 발생했습니다.";

	// 오류 코드
	public static final String ERROR_CODE_MAX_ATTEMPTS = "MAX_ATTEMPTS_EXCEEDED";
	public static final String ERROR_CODE_EXPIRED = "VERIFICATION_EXPIRED";

}
