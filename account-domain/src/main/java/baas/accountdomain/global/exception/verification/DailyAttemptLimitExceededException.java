package baas.accountdomain.global.exception.verification;

import baas.accountdomain.global.exception.errorCode.VerificationErrorCode;
import baas.common.error.BaseErrorException;

public class DailyAttemptLimitExceededException extends BaseErrorException {

	public DailyAttemptLimitExceededException() {
		super(VerificationErrorCode.DAILY_ATTEMPT_LIMIT_EXCEEDED);
	}

}
