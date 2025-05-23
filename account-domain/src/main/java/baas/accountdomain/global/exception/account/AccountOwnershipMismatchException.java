package baas.accountdomain.global.exception.account;

import baas.accountdomain.global.exception.errorCode.AccountErrorCode;
import baas.common.error.BaseErrorException;

public class AccountOwnershipMismatchException extends BaseErrorException {

	public AccountOwnershipMismatchException() {
		super(AccountErrorCode.ACCOUNT_OWNERSHIP_MISMATCH);
	}
}
