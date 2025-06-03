package baas.accountdomain.global.exception.account;

import baas.accountdomain.global.exception.errorCode.AccountErrorCode;
import baas.common.error.BaseErrorException;

public class InvalidPasswordException extends BaseErrorException {
	public InvalidPasswordException() {
		super(AccountErrorCode.INVALID_PASSWORD);
	}
}
