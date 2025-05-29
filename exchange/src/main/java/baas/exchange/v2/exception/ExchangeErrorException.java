package baas.exchange.v2.exception;

import baas.common.ErrorReason;
import baas.common.error.BaseErrorException;

public class ExchangeErrorException extends BaseErrorException {
	public ExchangeErrorException(ExchangeErrorCode errorCode) {
		super(errorCode);
	}
	@Override
	public String getMessage() {
		ErrorReason er = super.getErrorReason();
		return er.getReason();
	}

}
