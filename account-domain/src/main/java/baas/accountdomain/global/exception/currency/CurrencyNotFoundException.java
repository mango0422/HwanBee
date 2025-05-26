package baas.accountdomain.global.exception.currency;

import baas.accountdomain.global.exception.errorCode.CurrencyErrorCode;
import baas.common.error.BaseErrorException;

public class CurrencyNotFoundException extends BaseErrorException {

	private CurrencyNotFoundException() {
		super(CurrencyErrorCode.CURRENCY_NOT_FOUND);
	}
}
