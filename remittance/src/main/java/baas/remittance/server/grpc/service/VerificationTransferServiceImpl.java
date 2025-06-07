package baas.remittance.server.grpc.service;

import java.time.Instant;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

import baas.grpc.account.verification.StatusRequest;
import baas.grpc.account.verification.StatusResponse;
import baas.grpc.account.verification.TransferRequest;
import baas.grpc.account.verification.TransferResponse;
import baas.grpc.account.verification.VerificationTransferServiceGrpc;
import baas.remittance.server.grpc.VerificationTransferService;
import baas.remittance.server.grpc.exception.ErrorMessages;
import baas.remittance.service.DistributedIdGenerator;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 입금 서비스 gRPC 구현체
 * 클라이언트의 입금 요청을 처리하고 결과를 반환합니다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VerificationTransferServiceImpl extends VerificationTransferServiceGrpc.VerificationTransferServiceImplBase {

	private final VerificationTransferService verificationTransferService;
	private final DistributedIdGenerator txIdGenerator;
	private final VerificationTransferRequestValidator verificationTransferRequestValidator;

	/**
	 * 입금 요청을 처리합니다.
	 *
	 * @param request 입금 요청 정보
	 * @param responseObserver 응답을 전달할 스트림 옵저버
	 */
	@Override
	public void sendTransfer(TransferRequest request, StreamObserver<TransferResponse> responseObserver) {
		verificationTransferRequestValidator.validate(request);

		// 거래 ID 생성
		String remTransactionId = txIdGenerator.generateTxId("REM");
		log.info("송금 요청 처리 시작: transactionId={}, fromAccount={}, toAccount={}, currency={}",
				remTransactionId, request.getFromAccount(), request.getToAccount(), request.getCurrency());

		// 0원 송금 로직 수행
		verificationTransferService.processVerification(request, remTransactionId);
		log.info("송금 검증 처리 완료: transactionId={}, fromAccount={}, toAccount={}",
				remTransactionId, request.getFromAccount(), request.getToAccount());

		// 응답 생성
		TransferResponse response = createSuccessResponse(request, remTransactionId);

		log.info("송금 처리 완료: depositId={}, 성공여부={}", remTransactionId, true);

		// 응답 전송
		responseObserver.onNext(response);
		responseObserver.onCompleted();

	}


	/**
	 * 성공 응답을 생성합니다.
	 *
	 * @param request 원본 요청 객체
	 * @return 생성된 응답 객체
	 */
	private TransferResponse createSuccessResponse(TransferRequest request, String remTransactionId) {
		return TransferResponse.newBuilder()
				.setSuccess(true)
				.setTransactionId(remTransactionId)
				.setVerificationId(request.getTransactionId())
				.build();
	}



	@Override
	public void getStatus(StatusRequest request, StreamObserver<StatusResponse> responseObserver) {
		log.info("송금 상태 조회 요청: transactionId={}", request.getTransactionId());

		// 상태 조회 로직 수행
		StatusResponse response = verificationTransferService.getStatus(request);

		if (response == null) {
			log.warn("송금 상태 조회 실패: transactionId={} - 상태를 찾을 수 없음", request.getTransactionId());
			responseObserver.onError(new IllegalArgumentException(ErrorMessages.TRANSACTION_NOT_FOUND));
			return;
		}

		log.info("송금 상태 조회 완료: transactionId={}, status={}", request.getTransactionId(), response.getStatus());

		responseObserver.onNext(response);
		responseObserver.onCompleted();
	}

}

