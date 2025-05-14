package baas.account.global.exception.currency;

import baas.account.global.exception.errorCode.CurrencyErrorCode;
import baas.common.error.BaseErrorException;

public class CurrencyNotSupportedException extends BaseErrorException {

	public CurrencyNotSupportedException() {
		super(CurrencyErrorCode.CURRENCY_NOT_SUPPORTED);
	}
}
