package baas.accountdomain.global.exception.account;

import baas.accountdomain.global.exception.errorCode.AccountErrorCode;
import baas.common.error.BaseErrorException;

public class AccountCreationRestrictionException extends BaseErrorException {
	public AccountCreationRestrictionException() {
		super(AccountErrorCode.ACCOUNT_CREATION_RESTRICTION);
	}
}
