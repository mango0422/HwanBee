package baas.accountdomain.global.exception.grpc;

import baas.accountdomain.global.exception.errorCode.GrpcErrorCode;
import baas.common.error.BaseErrorException;

public class GrpcTransferException extends BaseErrorException {

	public GrpcTransferException() {
		super(GrpcErrorCode.GRPC_TRANSFER_FAILED);
	}
}
