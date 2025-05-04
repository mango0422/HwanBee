package baas.customer.member.exception;

import baas.common.ErrorReason;
import baas.common.error.BaseErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MemberErrorCode implements BaseErrorCode {
	MEMBER_NOT_FOUND(404,"MEMBER_NOT_FOUND", "회원 정보를 찾을 수 없습니다.");

	private final String code;
	private final String reason;

	@Override
	public ErrorReason getErrorReason() {
		return ErrorReason.of(code, reason);
	}
}
