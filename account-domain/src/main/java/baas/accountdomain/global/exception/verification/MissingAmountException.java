package baas.accountdomain.global.exception.verification;

import baas.accountdomain.global.exception.errorCode.VerificationErrorCode;
import baas.common.error.BaseErrorException;

public class MissingAmountException extends BaseErrorException {
	public MissingAmountException() {
		super(VerificationErrorCode.MISSING_AMOUNT);
	}
}
