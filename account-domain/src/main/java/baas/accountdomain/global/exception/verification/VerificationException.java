package baas.accountdomain.global.exception.verification;

import baas.accountdomain.global.exception.errorCode.VerificationErrorCode;
import baas.common.error.BaseErrorException;

public class VerificationException extends BaseErrorException {

	public VerificationException() {
		super(VerificationErrorCode.VERIFICATION_FAILED);
	}
}
