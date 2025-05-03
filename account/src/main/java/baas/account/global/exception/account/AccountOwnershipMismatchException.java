package baas.account.global.exception.account;

import baas.account.global.exception.errorCode.AccountErrorCode;
import baas.common.error.BaseErrorException;

public class AccountOwnershipMismatchException extends BaseErrorException {

	public static final BaseErrorException EXCEPTION = new AccountOwnershipMismatchException();

	private AccountOwnershipMismatchException() {
		super(AccountErrorCode.ACCOUNT_OWNERSHIP_MISMATCH);
	}
}
