package baas.accountdomain.global.exception.currency;

import baas.accountdomain.global.exception.errorCode.CurrencyErrorCode;
import baas.common.error.BaseErrorException;

public class CurrencyNotSupportedException extends BaseErrorException {

	public CurrencyNotSupportedException() {
		super(CurrencyErrorCode.CURRENCY_NOT_SUPPORTED);
	}
}
