package baas.deposit.grpc.service;

import java.time.Instant;

import org.springframework.stereotype.Component;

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

		log.info("입금 요청 수신: transactionId={}, 계좌번호={}, 금액={}, 통화={}",
			request.getTransactionId(), request.getAccountNumber(), request.getAmount(), request.getCurrency());

		try {
			// 요청 유효성 검사
			validateRequest(request);

			/* 계좌 서비스를 통한 입금 처리
			boolean depositResult = accountService.deposit(
				request.getAccountNumber(),
				request.getAmount(),
				request.getCurrency(),
				request.getPurpose(),
				transactionId);

			 */

			// 응답 생성
			DepositResponse response = createSuccessResponse(request);

			log.info("입금 처리 완료: depositId={}, 성공여부={}", depositId, true);

			// 응답 전송
			responseObserver.onNext(response);
			responseObserver.onCompleted();

		} catch (IllegalArgumentException e) {
			// 잘못된 요청 파라미터 처리
			log.warn("입금 요청 파라미터 오류: transactionId={}, depositId={} ,오류={}", request.getTransactionId(), depositId ,e.getMessage());
			handleError(responseObserver, Status.INVALID_ARGUMENT, e.getMessage(), depositId);

		} /*catch (InsufficientResourceException e) {
			// 자원 부족 오류 처리 (계좌 용량 초과 등)
			log.warn("입금 처리 중 자원 부족 오류: transactionId={}, 오류={}", transactionId, e.getMessage());
			handleError(responseObserver, Status.RESOURCE_EXHAUSTED, e.getMessage(), transactionId);

		}*/ catch (Exception e) {
			// 기타 예외 처리
			log.error("입금 요청 파라미터 오류: transactionId={}, depositId={} ,오류={}", request.getTransactionId(), depositId ,e.getMessage());
			handleError(responseObserver, Status.INTERNAL, "입금 처리 중 내부 오류가 발생했습니다",  depositId);
		}
	}

	/**
	 * 요청의 유효성을 검사합니다.
	 *
	 * @param request 검사할 요청 객체
	 * @throws IllegalArgumentException 유효하지 않은 요청인 경우
	 */
	private void validateRequest(DepositRequest request) {
		if (request.getAccountNumber() == null || request.getAccountNumber().trim().isEmpty()) {
			throw new IllegalArgumentException("계좌번호는 필수 입력값입니다");
		}

		if (request.getAmount() <= 0) {
			throw new IllegalArgumentException("입금 금액은 0보다 커야 합니다");
		}

		if (request.getCurrency() == null || request.getCurrency().trim().isEmpty()) {
			throw new IllegalArgumentException("통화 코드는 필수 입력값입니다");
		}
	}

	/**
	 * 성공 응답을 생성합니다.
	 *
	 * @param request 원본 요청 객체
	 * @return 생성된 응답 객체
	 */
	private DepositResponse createSuccessResponse(DepositRequest request) {
		return DepositResponse.newBuilder()
			.setSuccess(true)
			.setTransactionId(request.getTransactionId())
			.setResultMessage(String.format("계좌 %s에 %d %s 입금 완료",
				request.getAccountNumber(), request.getAmount(), request.getCurrency()))
			.setProcessedAt(ISO_FORMATTER.format(Instant.now()))
			.build();
	}

	/**
	 * 오류 응답을 생성하고 전송합니다.
	 *
	 * @param responseObserver 응답 옵저버
	 * @param status gRPC 상태 코드
	 * @param errorMessage 오류 메시지
	 * @param transactionId 트랜잭션 ID
	 */
	private void handleError(
		StreamObserver<DepositResponse> responseObserver,
		Status status,
		String errorMessage,
		String transactionId) {

		// 오류 응답 생성
		DepositResponse errorResponse = DepositResponse.newBuilder()
			.setSuccess(false)
			.setTransactionId(transactionId)
			.setResultMessage(errorMessage)
			.setProcessedAt(ISO_FORMATTER.format(Instant.now()))
			.build();

		// 응답 전송
		responseObserver.onNext(errorResponse);
		responseObserver.onCompleted();
	}
}

