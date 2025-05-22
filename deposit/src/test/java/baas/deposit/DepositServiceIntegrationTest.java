package baas.deposit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.test.context.junit.jupiter.SpringExtension;


import baas.deposit.grpc.exception.ErrorMessages;
import baas.deposit.grpc.service.DepositRequestValidator;
import baas.deposit.grpc.service.DepositServiceImpl;
import baas.deposit.service.DepositService;
import baas.deposit.service.TransactionIdGenerator;

import baas.grpc.account.deposit.DepositRequest;
import baas.grpc.account.deposit.DepositResponse;
import baas.grpc.account.deposit.DepositServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.testing.StreamRecorder;

/**
 * Armeria와 GrpcExceptionMapper를 사용한 예외 처리를 테스트하는 통합 테스트입니다.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class DepositServiceIntegrationTest {

	@Autowired
	private DepositServiceImpl depositServiceImpl;

	@Mock
	private DepositService depositService;

	@Mock
	private DepositRequestValidator validator;

	@Mock
	private TransactionIdGenerator transactionIdGenerator;

	private static ManagedChannel channel;
	private static DepositServiceGrpc.DepositServiceBlockingStub blockingStub;
	private static DepositServiceGrpc.DepositServiceStub asyncStub;

	@BeforeAll
	public static void setup() {
		// 테스트용 gRPC 클라이언트 설정
		channel = ManagedChannelBuilder.forAddress("localhost", 9090)
			.usePlaintext()
			.build();

		blockingStub = DepositServiceGrpc.newBlockingStub(channel);
		asyncStub = DepositServiceGrpc.newStub(channel);
	}

	@AfterAll
	public static void tearDown() {
		channel.shutdown();
		try {
			channel.awaitTermination(5, TimeUnit.SECONDS);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	@Test
	@DisplayName("계좌 업데이트 실패 시 IllegalArgumentException이 GrpcExceptionMapper를 통해 INVALID_ARGUMENT 상태 코드로 변환되는지 테스트")
	void shouldMapIllegalArgumentExceptionToInvalidArgumentStatus() {
		// Given
		String depositId = "DEP20240503123456789";
		String accountNumber = "1234567890";

		DepositRequest request = DepositRequest.newBuilder()
			.setTransactionId("TX123456789")
			.setAccountNumber(accountNumber)
			.setAmount(100)
			.setCurrency("KRW")
			.setPurpose("테스트")
			.build();

		// Mocking 설정
		when(transactionIdGenerator.generateDepositTxId()).thenReturn(depositId);

		// IllegalArgumentException을 던지도록 설정 (try-catch 없이 예외 전파)
		doThrow(new IllegalArgumentException(ErrorMessages.ACCOUNT_UPDATE_FAILED))
			.when(depositService).processDeposit(any(DepositRequest.class), anyString());

		// When & Then
		StreamRecorder<DepositResponse> responseObserver = StreamRecorder.create();
		depositServiceImpl.deposit(request, responseObserver);

		// 비동기 응답 대기
		try {
			responseObserver.awaitCompletion(5, TimeUnit.SECONDS);
		} catch (Exception e) {
			throw new RuntimeException("Test timed out", e);
		}

		// 에러 발생 확인
		assertTrue(responseObserver.getError() != null, "에러가 발생해야 합니다");

		// GrpcExceptionMapper가 적절히 변환했는지 확인
		Throwable error = responseObserver.getError();
		assertTrue(error instanceof StatusRuntimeException, "gRPC 상태 예외가 발생해야 합니다");

		StatusRuntimeException statusException = (StatusRuntimeException) error;
		assertEquals(Status.Code.INVALID_ARGUMENT, statusException.getStatus().getCode(),
			"INVALID_ARGUMENT 상태 코드가 반환되어야 합니다");
		assertEquals(ErrorMessages.ACCOUNT_UPDATE_FAILED, statusException.getStatus().getDescription(),
			"적절한 오류 메시지가 포함되어야 합니다");
	}

	@Test
	@DisplayName("DepositException이 GrpcExceptionMapper를 통해 INTERNAL 상태 코드로 변환되는지 테스트")
	void shouldMapDepositExceptionToInternalStatus() {
		// Given
		String depositId = "DEP20240503123456789";
		String accountNumber = "1234567890";

		DepositRequest request = DepositRequest.newBuilder()
			.setTransactionId("TX123456789")
			.setAccountNumber(accountNumber)
			.setAmount(100)
			.setCurrency("KRW")
			.setPurpose("테스트")
			.build();

		// Mocking 설정
		when(transactionIdGenerator.generateDepositTxId()).thenReturn(depositId);

		// DepositException을 던지도록 설정 (try-catch 없이 예외 전파)
		doThrow(new IllegalArgumentException(ErrorMessages.ACCOUNT_NOT_FOUND))
			.when(depositService).processDeposit(any(DepositRequest.class), anyString());

		// When & Then
		StreamRecorder<DepositResponse> responseObserver = StreamRecorder.create();
		depositServiceImpl.deposit(request, responseObserver);

		// 비동기 응답 대기
		try {
			responseObserver.awaitCompletion(5, TimeUnit.SECONDS);
		} catch (Exception e) {
			throw new RuntimeException("Test timed out", e);
		}

		// 에러 발생 확인
		assertTrue(responseObserver.getError() != null, "에러가 발생해야 합니다");

		// GrpcExceptionMapper가 적절히 변환했는지 확인
		Throwable error = responseObserver.getError();
		assertTrue(error instanceof StatusRuntimeException, "gRPC 상태 예외가 발생해야 합니다");

		StatusRuntimeException statusException = (StatusRuntimeException) error;
		assertEquals(Status.Code.INTERNAL, statusException.getStatus().getCode(),
			"INTERNAL 상태 코드가 반환되어야 합니다");
		assertEquals(ErrorMessages.ACCOUNT_NOT_FOUND, statusException.getStatus().getDescription(),
			"적절한 오류 메시지가 포함되어야 합니다");
	}

	@Test
	@DisplayName("검증 실패 시 IllegalArgumentException이 GrpcExceptionMapper를 통해 INVALID_ARGUMENT 상태 코드로 변환되는지 테스트")
	void shouldMapValidationExceptionToInvalidArgumentStatus() {
		// Given
		String depositId = "DEP20240503123456789";
		String accountNumber = "1234567890";

		DepositRequest request = DepositRequest.newBuilder()
			.setTransactionId("TX123456789")
			.setAccountNumber(accountNumber)
			.setAmount(-100)  // 잘못된 금액
			.setCurrency("KRW")
			.setPurpose("테스트")
			.build();

		// Mocking 설정
		when(transactionIdGenerator.generateDepositTxId()).thenReturn(depositId);

		// 검증 예외를 던지도록 설정 (try-catch 없이 예외 전파)
		doThrow(new IllegalArgumentException(ErrorMessages.AMOUNT_MUST_BE_POSITIVE))
			.when(validator).validate(request);

		// When & Then
		StreamRecorder<DepositResponse> responseObserver = StreamRecorder.create();
		depositServiceImpl.deposit(request, responseObserver);

		// 비동기 응답 대기
		try {
			responseObserver.awaitCompletion(5, TimeUnit.SECONDS);
		} catch (Exception e) {
			throw new RuntimeException("Test timed out", e);
		}

		// 에러 발생 확인
		assertTrue(responseObserver.getError() != null, "에러가 발생해야 합니다");

		// GrpcExceptionMapper가 적절히 변환했는지 확인
		Throwable error = responseObserver.getError();
		assertTrue(error instanceof StatusRuntimeException, "gRPC 상태 예외가 발생해야 합니다");

		StatusRuntimeException statusException = (StatusRuntimeException) error;
		assertEquals(Status.Code.INVALID_ARGUMENT, statusException.getStatus().getCode(),
			"INVALID_ARGUMENT 상태 코드가 반환되어야 합니다");
		assertEquals(ErrorMessages.AMOUNT_MUST_BE_POSITIVE, statusException.getStatus().getDescription(),
			"적절한 오류 메시지가 포함되어야 합니다");
	}
}
