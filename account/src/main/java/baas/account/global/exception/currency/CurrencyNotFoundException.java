package baas.account.global.exception.currency;

import baas.account.global.exception.errorCode.CurrencyErrorCode;
import baas.common.error.BaseErrorException;

public class CurrencyNotFoundException extends BaseErrorException {

	private CurrencyNotFoundException() {
		super(CurrencyErrorCode.CURRENCY_NOT_FOUND);
	}
}
