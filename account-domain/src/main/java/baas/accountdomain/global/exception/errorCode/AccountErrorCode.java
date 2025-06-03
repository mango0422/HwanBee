package baas.accountdomain.global.exception.errorCode;

import static baas.common.consts.HwanBeeConsts.*;

import baas.common.ErrorReason;
import baas.common.error.BaseErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AccountErrorCode implements BaseErrorCode {
	ACCOUNT_NOT_FOUND(NOT_FOUND, "ACCOUNT_NOT_FOUND", "계좌를 찾을 수 없습니다."),
	ACCOUNT_INVALID(BAD_REQUEST, "ACCOUNT_INVALID", "계좌가 유효하지 않습니다."),
	ACCOUNT_CREATION_RESTRICTION(FORBIDDEN, "ACCOUNT_CREATION_RESTRICTION", "계좌 생성 제한이 있습니다."),
	ACCOUNT_CREATION_FAILED(INTERNAL_SERVER, "ACCOUNT_CREATION_FAILED", "계좌 생성에 실패했습니다."),
	ACCOUNT_TYPE_NOT_FOUND(NOT_FOUND, "ACCOUNT_TYPE_NOT_FOUND", "계좌 유형을 찾을 수 없습니다."),
	ACCOUNT_OWNERSHIP_MISMATCH(UNAUTHORIZED, "ACCOUNT_OWNERSHIP_MISMATCH", "계좌 소유권이 일치하지 않습니다."),
	INVALID_PASSWORD(UNAUTHORIZED, "INVALID_PASSWORD", "비밀번호가 유효하지 않습니다.");

	private final int status;
	private final String code;
	private final String reason;


	@Override
	public ErrorReason getErrorReason() {
		return ErrorReason.of(status, code, reason);
	}
}
