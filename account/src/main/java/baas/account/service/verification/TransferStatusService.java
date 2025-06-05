package baas.account.service.verification;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import baas.account.grpc.client.VerificationTransferGrpcClient;
import baas.grpc.account.verification.StatusRequest;
import baas.grpc.account.verification.StatusResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferStatusService {

	private final VerificationTransferGrpcClient grpcClient;

	/**
	 * 송금 상태 확인
	 */
	public boolean isTransferCompleted(String transactionId) {
		try {
			StatusRequest request = StatusRequest.newBuilder()
				.setTransactionId(transactionId)
				.build();

			StatusResponse response = grpcClient.getStatus(request);

			return "COMPLETED".equals(response.getStatus()) || "SUCCESS".equals(response.getStatus());

		} catch (Exception e) {
			log.error("송금 상태 확인 실패: transactionId={}", transactionId, e);
			return false;
		}
	}
}
