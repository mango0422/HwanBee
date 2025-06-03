package baas.exchange.v2.exception;

import baas.common.ErrorReason;
import baas.common.error.BaseErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExchangeErrorCode implements BaseErrorCode {

	ACCOUNT_NOT_MINUS(409, "ACCOUNT_NOT_MINUS", "계좌는 마이너스가 될 수 없습니다."),
	ACCOUNT_NOT_FOUND(409, "ACCOUNT_NOT_FOUND","계좌가 존재하지 않습니다.");


	private final int status;
	private final String code;
	private final String reason;

	@Override
	public ErrorReason getErrorReason() {
		return ErrorReason.of(status, code, reason);
	}
}
