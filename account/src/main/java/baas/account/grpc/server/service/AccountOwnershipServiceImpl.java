package baas.account.grpc.server.service;

import org.springframework.stereotype.Component;

import baas.account.grpc.server.exception.ErrorMessages;
import baas.account.service.account.AccountOwnershipCheckService;
import baas.grpc.account.accountownership.AccountOwnershipServiceGrpc;
import baas.grpc.account.accountownership.CheckOwnershipRequest;
import baas.grpc.account.accountownership.CheckOwnershipResponse;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 계정 소유주 확인 gRPC 구현체
 * 클라이언트의 계정 소유주 확인 요청을 처리하고 결과를 반환합니다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AccountOwnershipServiceImpl extends AccountOwnershipServiceGrpc.AccountOwnershipServiceImplBase {

	private final AccountOwnershipCheckService accountOwnershipCheckService;
	private final AccountOwnershipRequestValidator accountOwnershipRequestValidator;

	/**
	 * 계정 소유권 확인 요청을 처리합니다.
	 *
	 * @param request 계정 소유권 확인 요청 정보
	 * @param responseObserver 응답을 전달할 스트림 옵저버
	 */
	@Override
	public void checkOwnership(CheckOwnershipRequest request, StreamObserver<CheckOwnershipResponse> responseObserver) {
		log.info("계정 소유권 확인 요청 시작: userId={}, accountNumber={}, currencyCode={}",
			request.getUserId(), request.getAccountNumber(), request.getCurrencyCode());

		try {
			// 1. 요청 데이터 검증
			accountOwnershipRequestValidator.validate(request);

			// 2. 계정 소유권 확인 로직 수행
			boolean isOwner = accountOwnershipCheckService.validateUserAccountOwnership(
				request.getUserId(),
				request.getAccountNumber(),
				request.getCurrencyCode()
			);

			// 3. 응답 생성 및 전송
			CheckOwnershipResponse response = createOwnershipResponse(request, isOwner);
			responseObserver.onNext(response);
			responseObserver.onCompleted();

			// 4. 로깅
			logOwnershipCheckResult(request, isOwner);

		} catch (IllegalArgumentException e) {
			log.warn("계정 소유권 확인 요청 검증 실패: userId={}, accountNumber={}, error={}",
				request.getUserId(), request.getAccountNumber(), e.getMessage());
			responseObserver.onError(Status.INVALID_ARGUMENT
				.withDescription(e.getMessage())
				.asRuntimeException());

		} catch (Exception e) {
			log.error("계정 소유권 확인 중 예상치 못한 오류 발생: userId={}, accountNumber={}, error={}",
				request.getUserId(), request.getAccountNumber(), e.getMessage(), e);
			responseObserver.onError(Status.INTERNAL
				.withDescription("서버 내부 오류가 발생했습니다.")
				.asRuntimeException());
		}
	}

	/**
	 * 소유권 확인 응답을 생성합니다.
	 *
	 * @param request 원본 요청 객체
	 * @param isOwner 소유권 확인 결과
	 * @return 생성된 응답 객체
	 */
	private CheckOwnershipResponse createOwnershipResponse(CheckOwnershipRequest request, boolean isOwner) {
		String message = isOwner ? "계정 소유권 확인 성공" : "계정 소유권 확인 실패";

		return CheckOwnershipResponse.newBuilder()
			.setIsOwner(isOwner)
			.setMessage(message)
			.setUserId(request.getUserId())
			.setAccountNumber(request.getAccountNumber())
			.build();
	}

	/**
	 * 소유권 확인 결과를 로깅합니다.
	 *
	 * @param request 원본 요청 객체
	 * @param isOwner 소유권 확인 결과
	 */
	private void logOwnershipCheckResult(CheckOwnershipRequest request, boolean isOwner) {
		if (isOwner) {
			log.info("계정 소유권 확인 성공: userId={}, accountNumber={}, currencyCode={}",
				request.getUserId(), request.getAccountNumber(), request.getCurrencyCode());
		} else {
			log.warn("계정 소유권 확인 실패: userId={}, accountNumber={}, currencyCode={} - 사용자가 해당 계정의 소유자가 아닙니다",
				request.getUserId(), request.getAccountNumber(), request.getCurrencyCode());
		}
	}
}
