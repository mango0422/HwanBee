package baas.accountdomain.global.exception.account;

import baas.accountdomain.global.exception.errorCode.AccountErrorCode;
import baas.common.error.BaseErrorException;

	public class AccountCreationFailedException extends BaseErrorException {
	public AccountCreationFailedException() {
		super(AccountErrorCode.ACCOUNT_CREATION_FAILED);
	}
}
