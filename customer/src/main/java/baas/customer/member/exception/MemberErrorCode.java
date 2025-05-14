package baas.customer.member.exception;

import baas.common.ErrorReason;
import baas.common.error.BaseErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MemberErrorCode implements BaseErrorCode {
	AUTHENTICATION_FAILED(401, "AUTHENTICATION_FAILED", "로그인에 실패했습니다."),
	UNAUTHORIZED  (401, "UNAUTHORIZED",  "인증 정보가 없습니다."),
	ACCESS_DENIED(403, "ACCESS_DENIED", "접근 권한이 없습니다."),
	MEMBER_NOT_FOUND(404,"MEMBER_NOT_FOUND", "회원 정보를 찾을 수 없습니다."),
	MEMBER_ALREADY_EXISTS(409, "MEMBER_ALREADY_EXISTS","이미 가입된 이메일입니다.");

	private final int status;
	private final String code;
	private final String reason;

	@Override
	public ErrorReason getErrorReason() {
		return ErrorReason.of(status, code, reason);
	}
}
