package baas.deposit.grpc.service;

import java.time.Instant;

import org.springframework.stereotype.Component;

import baas.deposit.grpc.exception.ErrorMessages;
import baas.deposit.repository.AccountRepository;
import baas.deposit.service.DepositService;
import baas.deposit.service.TransactionIdGenerator;
import baas.grpc.account.deposit.DepositRequest;
import baas.grpc.account.deposit.DepositResponse;
import baas.grpc.account.deposit.DepositServiceGrpc;
import io.grpc.stub.StreamObserver;

import java.time.format.DateTimeFormatter;


import io.grpc.Status;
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


	// ISO-8601 형식의 날짜/시간 포맷터
	private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_INSTANT;

	/**
	 * 입금 요청을 처리합니다.
	 *
	 * @param request 입금 요청 정보
	 * @param responseObserver 응답을 전달할 스트림 옵저버
	 */
	@Override
	public void deposit(DepositRequest request, StreamObserver<DepositResponse> responseObserver) {
		String depositId = TransactionIdGenerator.generateDepositTxId();

		log.info("입금 요청 수신: transactionId={}, depositId={}, 계좌번호={}, 금액={}, 통화={}",
			request.getTransactionId(), depositId, request.getAccountNumber(), request.getAmount(), request.getCurrency());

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
	 * 요청의 유효성을 검사합니다.
	 *
	 * @param request 검사할 요청 객체
	 * @throws IllegalArgumentException 유효하지 않은 요청인 경우
	 */
	private void validateRequest(DepositRequest request) {
		if (request.getAccountNumber() == null || request.getAccountNumber().trim().isEmpty()) {
			throw new IllegalArgumentException(ErrorMessages.ACCOUNT_NUMBER_REQUIRED);
		}

		if (request.getAmount() <= 0) {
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
	private DepositResponse createSuccessResponse(DepositRequest request, String depositId) {
		return DepositResponse.newBuilder()
			.setSuccess(true)
			.setTransactionId(request.getTransactionId())
			.setResultMessage(String.format("계좌 %s에 %d %s 입금 완료",
				request.getAccountNumber(), request.getAmount(), request.getCurrency()))
			.setProcessedAt(ISO_FORMATTER.format(Instant.now()))
			.build();
	}
}

