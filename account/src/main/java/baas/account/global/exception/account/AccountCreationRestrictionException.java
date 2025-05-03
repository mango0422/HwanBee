package baas.account.global.exception.account;

import baas.account.global.exception.errorCode.AccountErrorCode;
import baas.common.error.BaseErrorException;

public class AccountCreationRestrictionException extends BaseErrorException {
	public static final BaseErrorException EXCEPTION = new AccountCreationRestrictionException();

	private AccountCreationRestrictionException() {
		super(AccountErrorCode.ACCOUNT_CREATION_RESTRICTION);
	}
}
