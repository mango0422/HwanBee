package baas.account.global.exception.account;

import baas.account.global.exception.errorCode.AccountErrorCode;
import baas.common.error.BaseErrorException;

public class AccountTypeNotFoundException extends BaseErrorException {

	public AccountTypeNotFoundException() {
		super(AccountErrorCode.ACCOUNT_TYPE_NOT_FOUND);
	}
}
