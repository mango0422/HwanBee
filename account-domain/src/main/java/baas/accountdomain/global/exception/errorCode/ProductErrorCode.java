package baas.accountdomain.global.exception.errorCode;

import static baas.common.consts.HwanBeeConsts.*;

import baas.common.ErrorReason;
import baas.common.error.BaseErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ProductErrorCode implements BaseErrorCode {
	PRODUCT_NOT_FOUND(NOT_FOUND, "PRODUCT_NOT_FOUND", "상품을 찾을 수 없습니다."),
	PRODUCT_NOT_ACTIVE(BAD_REQUEST, "PRODUCT_NOT_ACTIVE", "상품이 활성화되지 않았습니다."),
	PRODUCT_NOT_SUPPORTED(BAD_REQUEST, "PRODUCT_NOT_SUPPORTED", "지원하지 않는 계좌 유형입니다.");


	private final int status;
	private final String code;
	private final String reason;


	@Override
	public ErrorReason getErrorReason() {
		return ErrorReason.of(status, code, reason);
	}
}
