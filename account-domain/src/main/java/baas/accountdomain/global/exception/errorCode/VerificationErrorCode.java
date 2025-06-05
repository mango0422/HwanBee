package baas.accountdomain.global.exception.errorCode;

import static baas.common.consts.HwanBeeConsts.*;

import baas.common.ErrorReason;
import baas.common.error.BaseErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum VerificationErrorCode implements BaseErrorCode {
	VERIFICATION_FAILED(INTERNAL_SERVER, "VERIFICATION_FAILED", "인증에 실패했습니다."),
	DUPLICATE_VERIFICATION_IN_PROGRESS(INTERNAL_SERVER, "DUPLICATE_VERIFICATION_IN_PROGRESS", "이미 진행 중인 인증이 있습니다."),
	MISSING_AMOUNT(INTERNAL_SERVER, "MISSING_AMOUNT", "송금 금액이 누락되었습니다."),
	DAILY_ATTEMPT_LIMIT_EXCEEDED(INTERNAL_SERVER, "DAILY_ATTEMPT_LIMIT_EXCEEDED", "오늘 인증 시도 횟수를 초과했습니다.");
	private final int status;
	private final String code;
	private final String reason;


	@Override
	public ErrorReason getErrorReason() {
		return ErrorReason.of(status, code, reason);
	}
}
