package baas.account.global.exception.errorCode;

import baas.common.ErrorReason;
import baas.common.error.BaseErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CurrencyErrorCode implements BaseErrorCode {
	CURRENCY_NOT_FOUND("CURRENCY_NOT_FOUND", "통화를 찾을 수 없습니다."),
	CURRENCY_INVALID("CURRENCY_INVALID", "유효하지 않은 통화입니다."),
	CURRENCY_NOT_SUPPORTED("CURRENCY_NOT_SUPPORTED", "지원하지 않는 통화입니다.");

	private final String code;
	private final String reason;

	@Override
	public ErrorReason getErrorReason() {
		return ErrorReason.of(code, reason);
	}
}
