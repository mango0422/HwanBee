package baas.accountdomain.global.exception.errorCode;

import static baas.common.consts.HwanBeeConsts.*;


import baas.common.ErrorReason;
import baas.common.error.BaseErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum GrpcErrorCode implements BaseErrorCode {
	GRPC_TRANSFER_FAILED(INTERNAL_SERVER, "GRPC_TRANSFER_FAILED", "송금 gRPC 호출에 실패했습니다.");
	private final int status;
	private final String code;
	private final String reason;


	@Override
	public ErrorReason getErrorReason() {
		return ErrorReason.of(status, code, reason);
	}
}
