package baas.deposit.grpc.service;

import java.time.Instant;

import org.springframework.stereotype.Component;

import baas.deposit.grpc.exception.ErrorMessages;
import baas.deposit.service.DepositService;
import baas.deposit.service.TransactionIdGenerator;
import baas.deposit.service.cache.IdempotencyService;
import baas.grpc.account.deposit.CompensateDepositRequest;
import baas.grpc.account.deposit.CompensateDepositResponse;
import baas.grpc.account.deposit.DepositRequest;
import baas.grpc.account.deposit.DepositResponse;
import baas.grpc.account.deposit.DepositServiceGrpc;
import baas.grpc.account.withdrawal.CompensateWithdrawRequest;
import baas.grpc.account.withdrawal.CompensateWithdrawResponse;
import baas.grpc.account.withdrawal.WithdrawResponse;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import java.time.format.DateTimeFormatter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 입금 서비스 gRPC 구현체
 * 클라이언트의 입금 요청을 처리하고 결과를 반환합니다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DepositServiceImpl extends DepositServiceGrpc.DepositServiceImplBase {

	private final DepositService depositService;
	private final DepositRequestValidator depositRequestValidator;
	private final IdempotencyService idempotencyService;

	// ISO-8601 형식의 날짜/시간 포맷터
	private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_INSTANT;

	/**
	 * 입금 요청을 처리합니다.
	 *
	 * @param request          입금 요청 정보
	 * @param responseObserver 응답을 전달할 스트림 옵저버
	 */
	@Override
	public void deposit(DepositRequest request, StreamObserver<DepositResponse> responseObserver) {
		String depositId = TransactionIdGenerator.generateDepositTxId();

		log.info("입금 요청 수신: transactionId={}, depositId={}, 계좌번호={}, 금액={}, 통화={}",
				request.getTransactionId(), depositId, request.getAccountNumber(), request.getAmount(),
				request.getCurrency());

		String key = "deposit:tx:" + request.getTransactionId();
		Boolean exists = idempotencyService.exists(key);
		if (Boolean.TRUE.equals(exists)) {
			// 이미 처리된 요청 → 중복 응답 리턴
			DepositResponse response = createSuccessResponse(request, idempotencyService.get(key));
			responseObserver.onNext(response);
			responseObserver.onCompleted();
			return;
		}

		depositRequestValidator.validate(request);

		// 입금 로직 수행
		depositService.processDeposit(request, depositId);

		// 응답 생성
		DepositResponse response = createSuccessResponse(request, depositId);

		log.info("입금 처리 완료: depositId={}, 성공여부={}", depositId, true);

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
	private DepositResponse createSuccessResponse(DepositRequest request, String depositId) {
		return DepositResponse.newBuilder()
				.setSuccess(true)
				.setTransactionId(depositId)
				.setResultMessage(String.format("계좌 %s에 %d %s 입금 완료",
						request.getAccountNumber(), request.getAmount(), request.getCurrency()))
				.setProcessedAt(ISO_FORMATTER.format(Instant.now()))
				.build();
	}

	@Override
	public void compensateDeposit(CompensateDepositRequest request,
			StreamObserver<CompensateDepositResponse> responseObserver) {
		String compensatedWithdrawId = TransactionIdGenerator.generateDepositTxId();
		String key = "compensate:deposit:" + request.getTransactionId();
		if (Boolean.TRUE.equals(idempotencyService.exists(key))) {
			// 이미 보상 처리된 경우
			String depositId = idempotencyService.get(key);
			CompensateDepositResponse response = createSuccessResponseForCompensation(request, depositId);
			responseObserver.onNext(response);
			responseObserver.onCompleted();
			return;
		}

		try {
			depositService.compensateDeposit(request, compensatedWithdrawId);

			idempotencyService.save(key, compensatedWithdrawId);

			CompensateDepositResponse response = createSuccessResponseForCompensation(request, compensatedWithdrawId);
			responseObserver.onNext(response);
			responseObserver.onCompleted();
		} catch (Exception e) {
			log.error("보상 입금 처리 실패: {}", e.getMessage(), e);
			responseObserver.onError(
					Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
		}

	}

	private CompensateDepositResponse createSuccessResponseForCompensation(CompensateDepositRequest request,
			String depositId) {
		return CompensateDepositResponse.newBuilder()
				.setSuccess(true)
				.setTransactionId(depositId)
				.setResultMessage(String.format("계좌 %s에 대한 보상 입금 완료",
						request.getAccountNumber()))
				.setProcessedAt(ISO_FORMATTER.format(Instant.now()))
				.build();
	}
}
