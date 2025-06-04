package baas.account.grpc.client;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import baas.accountdomain.global.exception.grpc.GrpcTransferException;
import baas.grpc.account.verification.StatusRequest;
import baas.grpc.account.verification.StatusResponse;
import baas.grpc.account.verification.TransferRequest;
import baas.grpc.account.verification.TransferResponse;
import baas.grpc.account.verification.VerificationTransferServiceGrpc;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class VerificationTransferGrpcClient {

	private final VerificationTransferServiceGrpc.VerificationTransferServiceBlockingStub blockingStub;


	/**
	 * 송금 요청
	 */
	public TransferResponse sendTransfer(
		TransferRequest request
	) {

		try {
			log.debug("gRPC 송금 요청: transactionId={}", request.getTransactionId());
			return blockingStub.sendTransfer(request);
		} catch (StatusRuntimeException e) {
			log.error("gRPC 송금 실패: transactionId={}, status={}", request.getTransactionId(), e.getStatus().getCode());
			throw new GrpcTransferException();
		}
	}


	/**
	 * 상태 조회 (순수 gRPC 호출)
	 */
	public StatusResponse getStatus(StatusRequest request) {
		try {
			log.debug("gRPC 상태 조회: transactionId={}", request.getTransactionId());
			return blockingStub.getStatus(request);
		} catch (StatusRuntimeException e) {
			log.error("gRPC 상태 조회 실패: transactionId={}, status={}",
				request.getTransactionId(), e.getStatus().getCode());
			throw new GrpcTransferException();
		}
	}
}
