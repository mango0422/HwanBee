package baas.deposit;

import static org.assertj.core.api.Assertions.*;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.linecorp.armeria.client.Clients;

import com.linecorp.armeria.server.ServerBuilder;
import com.linecorp.armeria.server.grpc.GrpcService;
import com.linecorp.armeria.testing.junit5.server.ServerExtension;

import baas.deposit.grpc.service.DepositRequestValidator;
import baas.deposit.grpc.service.DepositServiceImpl;
import baas.deposit.service.DepositService;
import baas.grpc.account.deposit.DepositRequest;
import baas.grpc.account.deposit.DepositResponse;
import baas.grpc.account.deposit.DepositServiceGrpc;

/**
 * 통합 테스트: Armeria 서버와 gRPC 클라이언트를 사용한 통합 테스트
 */
@ExtendWith(MockitoExtension.class)
public class DepositIntegrationTest {

	@Mock
	private DepositService depositService;

	@Mock
	private DepositRequestValidator validator;

	@RegisterExtension
	final ServerExtension server = new ServerExtension() {
		@Override
		protected void configure(ServerBuilder sb) {
			GrpcService grpcService = GrpcService.builder()
					.addService(new DepositServiceImpl(depositService, validator, null))
					.build();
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
			DepositServiceGrpc.DepositServiceBlockingStub client = Clients.newClient(serverUri,
					DepositServiceGrpc.DepositServiceBlockingStub.class);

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
