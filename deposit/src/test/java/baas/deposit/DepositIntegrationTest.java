package baas.deposit;

import static org.assertj.core.api.Assertions.*;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.linecorp.armeria.client.Clients;

import com.linecorp.armeria.server.ServerBuilder;
import com.linecorp.armeria.server.grpc.GrpcService;
import com.linecorp.armeria.testing.junit5.server.ServerExtension;

import baas.deposit.grpc.service.DepositServiceImpl;
import baas.grpc.account.deposit.DepositRequest;
import baas.grpc.account.deposit.DepositResponse;
import baas.grpc.account.deposit.DepositServiceGrpc;

/**
 * 통합 테스트: Armeria 서버와 gRPC 클라이언트를 사용한 통합 테스트
 */
public class DepositIntegrationTest {

	// Armeria 테스트 서버 설정
	private static final ServerExtension server = new ServerExtension() {
		@Override
		protected void configure(ServerBuilder sb) {
			DepositServiceImpl depositService = new DepositServiceImpl();

			// gRPC 서비스 생성 및 등록
			GrpcService grpcService = GrpcService.builder()
				.addService(depositService)
				.build();

			// 루트 경로에 서비스 등록
			sb.serviceUnder("/", grpcService);

		}
	};

	@Test
	@DisplayName("Armeria 서버를 통한 gRPC 요청 및 응답이 정상적으로 작동한다")
	void shouldCommunicateSuccessfullyThroughArmeriaServer() {
		server.start();
		try {
			// given
			String serverUri = "gproto+http://localhost:" + server.httpPort() + "/";
			DepositServiceGrpc.DepositServiceBlockingStub client =
				Clients.newClient(serverUri, DepositServiceGrpc.DepositServiceBlockingStub.class);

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
			DepositResponse response = client.deposit(request);

			// then
			assertThat(response).isNotNull();
			assertThat(response.getSuccess()).isTrue();
			assertThat(response.getTransactionId()).isEqualTo(request.getTransactionId());
			assertThat(response.getResultMessage()).contains("입금 완료");

		} finally {
			server.stop();
		}
	}
}
