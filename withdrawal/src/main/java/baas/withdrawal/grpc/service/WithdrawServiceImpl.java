package baas.withdrawal.grpc.service;


import java.time.Instant;

import org.springframework.stereotype.Component;

import baas.grpc.account.withdrawal.CompensateWithdrawRequest;
import baas.grpc.account.withdrawal.CompensateWithdrawResponse;
import baas.grpc.account.withdrawal.WithdrawRequest;
import baas.grpc.account.withdrawal.WithdrawResponse;
import baas.grpc.account.withdrawal.WithdrawServiceGrpc;
import baas.withdrawal.grpc.exception.ErrorMessages;
import baas.withdrawal.service.TransactionIdGenerator;
import baas.withdrawal.service.WithdrawService;
import baas.withdrawal.service.cache.IdempotencyService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import java.time.format.DateTimeFormatter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 출금 서비스 gRPC 구현체
 * 클라이언트의 출금 요청을 처리하고 결과를 반환합니다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WithdrawServiceImpl extends WithdrawServiceGrpc.WithdrawServiceImplBase {

	private final WithdrawService withdrawService;
	private final WithdrawalRequestValidator withdrawRequestValidator;
	private final IdempotencyService idempotencyService;


	// ISO-8601 형식의 날짜/시간 포맷터
	private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_INSTANT;

	/**
	 * 출금 요청을 처리합니다.
	 *
	 * @param request 출금 요청 정보
	 * @param responseObserver 응답을 전달할 스트림 옵저버
	 */
	@Override
	public void withdraw(WithdrawRequest request, StreamObserver<WithdrawResponse> responseObserver) {
		String withdrawId = TransactionIdGenerator.generateWithdrawTxId();

		log.info("출금 요청 수신: transactionId={}, withdrawId={}, 계좌번호={}, 금액={}, 통화={}",
			request.getTransactionId(), withdrawId, request.getAccountNumber(), request.getAmount(), request.getCurrency());

		String key = "withdrawal:tx:" + request.getTransactionId();
		Boolean exists = idempotencyService.exists(key);
		if (Boolean.TRUE.equals(exists)) {
			// 이미 처리된 요청 → 중복 응답 리턴
			WithdrawResponse response = createSuccessResponse(request, idempotencyService.get(key));
			responseObserver.onNext(response);
			responseObserver.onCompleted();
			return;
		}


		withdrawRequestValidator.validate(request);

		//  로직 수행
		withdrawService.processWithdraw(request, withdrawId);

		// 응답 생성
		WithdrawResponse response = createSuccessResponse(request, withdrawId);

		log.info("출금 처리 완료: depositId={}, 성공여부={}", withdrawId, true);

		// 응답 전송
		responseObserver.onNext(response);
		responseObserver.onCompleted();

		idempotencyService.save(key, withdrawId);

	}


	/**
	 * 요청의 유효성을 검사합니다.
	 *
	 * @param request 검사할 요청 객체
	 * @throws IllegalArgumentException 유효하지 않은 요청인 경우
	 */
	private void validateRequest(WithdrawRequest request) {
		if (request.getAccountNumber() == null || request.getAccountNumber().trim().isEmpty()) {
			throw new IllegalArgumentException(ErrorMessages.ACCOUNT_NUMBER_REQUIRED);
		}

		if (request.getAmount() < 0) {
			throw new IllegalArgumentException(ErrorMessages.AMOUNT_MUST_BE_POSITIVE);
		}

		if (request.getCurrency() == null || request.getCurrency().trim().isEmpty()) {
			throw new IllegalArgumentException(ErrorMessages.CURRENCY_CODE_REQUIRED);
		}
	}

	/**
	 * 성공 응답을 생성합니다.
	 *
	 * @param request 원본 요청 객체
	 * @return 생성된 응답 객체
	 */
	private WithdrawResponse createSuccessResponse(WithdrawRequest request, String withdrawalId) {
		return WithdrawResponse.newBuilder()
			.setSuccess(true)
			.setTransactionId(withdrawalId)
			.setResultMessage(String.format("계좌 %s에 %d %s 출금 완료",
				request.getAccountNumber(), request.getAmount(), request.getCurrency()))
			.setProcessedAt(ISO_FORMATTER.format(Instant.now()))
			.build();
	}

	@Override
	public void compensateWithdraw(CompensateWithdrawRequest request, StreamObserver<CompensateWithdrawResponse> responseObserver){
		String compensatedWithdrawId = TransactionIdGenerator.generateWithdrawTxId();
		String key = "compensate:withdraw:" + request.getTransactionId();
		if (Boolean.TRUE.equals(idempotencyService.exists(key))) {
			// 이미 보상 처리된 경우
			String withdrawId = idempotencyService.get(key);
			CompensateWithdrawResponse response = createSuccessResponseForCompensation(request, withdrawId);
			responseObserver.onNext(response);
			responseObserver.onCompleted();
			return;
		}

		try {
			withdrawService.compensateWithdraw(request, compensatedWithdrawId);

			idempotencyService.save(key, compensatedWithdrawId);

			CompensateWithdrawResponse response = createSuccessResponseForCompensation(request, compensatedWithdrawId);
			responseObserver.onNext(response);
			responseObserver.onCompleted();
		} catch (Exception e) {
			log.error("보상 출금 처리 실패: {}", e.getMessage(), e);
			responseObserver.onError(
				Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException()
			);
		}


	}

	private CompensateWithdrawResponse createSuccessResponseForCompensation(CompensateWithdrawRequest request, String withdrawId) {
		return CompensateWithdrawResponse.newBuilder()
			.setSuccess(true)
			.setTransactionId(withdrawId)
			.setResultMessage(String.format("계좌 %s에 대한 보상 출금 완료",
				request.getAccountNumber()))
			.setProcessedAt(ISO_FORMATTER.format(Instant.now()))
			.build();
	}

}


