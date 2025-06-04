package baas.deposit;

import static org.assertj.core.api.Assertions.*;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import baas.deposit.grpc.service.DepositServiceImpl;
import baas.grpc.account.deposit.DepositRequest;
import baas.grpc.account.deposit.DepositResponse;

@SpringBootTest
public class DepositSpringBootIntegrationTest {

	@Autowired
	private DepositServiceImpl depositService;

	@Test
	@DisplayName("스프링 애플리케이션 컨텍스트에서 DepositService가 정상 작동한다")
	void shouldWorkCorrectlyInSpringContext() {
		// given
		TestStreamObserver<DepositResponse> responseObserver = new TestStreamObserver<>();
		DepositRequest request = DepositRequest.newBuilder()
			.setTransactionId("TX-20230517-123456")
			.setAccountNumber("1234567890")
			.setAmount(10000)
			.setCurrency("KRW")
			.setRequestDatetime(Instant.now().toString())
			.setPurpose("테스트 입금")
			.setRequesterSystem("test-client")
			.build();

		// when
		depositService.deposit(request, responseObserver);

		// then
		DepositResponse response = responseObserver.getResponse();
		assertThat(response).isNotNull();
		assertThat(response.getSuccess()).isTrue();
		assertThat(response.getTransactionId()).isEqualTo(request.getTransactionId());
	}


	/**
	 * gRPC 테스트를 위한 StreamObserver 구현
	 */
	private static class TestStreamObserver<T> implements io.grpc.stub.StreamObserver<T> {
		private T response;
		private Throwable error;
		private boolean completed = false;

		@Override
		public void onNext(T value) {
			this.response = value;
		}

		@Override
		public void onError(Throwable t) {
			this.error = t;
		}

		@Override
		public void onCompleted() {
			this.completed = true;
		}

		public T getResponse() {
			return response;
		}

		public Throwable getError() {
			return error;
		}

		public boolean isCompleted() {
			return completed;
		}
	}
}
