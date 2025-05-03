package baas.account.global.exception.errorCode;

import baas.common.ErrorReason;
import baas.common.error.BaseErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AccountErrorCode implements BaseErrorCode {
	ACCOUNT_NOT_FOUND( "ACCOUNT_NOT_FOUND", "계좌를 찾을 수 없습니다."),
	ACCOUNT_INVALID( "ACCOUNT_INVALID", "유효하지 않은 계좌입니다."),
	ACCOUNT_CREATION_RESTRICTION("ACCOUNT_CREATION_RESTRICTION", "계좌 생성 제한이 있습니다."),
	ACCOUNT_TYPE_NOT_FOUND("ACCOUNT_TYPE_NOT_FOUND", "계좌 유형을 찾을 수 없습니다."),
	ACCOUNT_OWNERSHIP_MISMATCH( "ACCOUNT_OWNERSHIP_MISMATCH", "계좌 소유권이 일치하지 않습니다.");

	private final String code;
	private final String reason;

	@Override
	public ErrorReason getErrorReason() {
		return ErrorReason.of(code, reason);
	}
}
