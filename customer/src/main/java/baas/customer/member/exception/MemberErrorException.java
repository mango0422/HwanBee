package baas.customer.member.exception;

import baas.common.ErrorReason;
import baas.common.error.BaseErrorException;

public class MemberErrorException extends BaseErrorException {
	public MemberErrorException(MemberErrorCode errorCode) {
		super(errorCode);
	}
	@Override
	public String getMessage() {
		ErrorReason er = super.getErrorReason();
		return er.getReason();
	}

}
