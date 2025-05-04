package baas.account.global.exception.account;

import baas.account.global.exception.errorCode.AccountErrorCode;
import baas.common.error.BaseErrorException;

public class AccountNotFoundException extends BaseErrorException {

	public AccountNotFoundException() {
		super(AccountErrorCode.ACCOUNT_NOT_FOUND);
	}
}
