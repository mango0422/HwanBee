package baas.account.global.exception.account;

import baas.account.global.exception.errorCode.AccountErrorCode;
import baas.common.error.BaseErrorException;

public class AccountTypeNotFoundException extends BaseErrorException {

	public static final BaseErrorException EXCEPTION = new AccountTypeNotFoundException();

	private AccountTypeNotFoundException() {
		super(AccountErrorCode.ACCOUNT_TYPE_NOT_FOUND);
	}
}
