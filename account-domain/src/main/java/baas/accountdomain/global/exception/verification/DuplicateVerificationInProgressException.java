package baas.accountdomain.global.exception.verification;

import baas.accountdomain.global.exception.errorCode.VerificationErrorCode;
import baas.common.error.BaseErrorException;

public class DuplicateVerificationInProgressException extends BaseErrorException {

	public DuplicateVerificationInProgressException() {
		super(VerificationErrorCode.DUPLICATE_VERIFICATION_IN_PROGRESS);
	}
}
