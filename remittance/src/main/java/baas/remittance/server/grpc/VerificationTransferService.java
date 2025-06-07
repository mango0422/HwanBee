package baas.remittance.server.grpc;


import static baas.remittance.global.util.AmountConverter.fromGrpcAmount;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import baas.grpc.account.verification.StatusRequest;
import baas.grpc.account.verification.StatusResponse;
import baas.grpc.account.verification.TransferRequest;
import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.global.exception.RemittanceException;
import baas.remittance.repository.RemittanceTransactionRepository;
import baas.remittance.server.grpc.exception.ErrorMessages;
import baas.remittance.server.grpc.service.VerificationDepositService;
import baas.remittance.service.command.RemittanceCommand;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 송금 검증 및 처리 서비스
 * gRPC 요청을 받아 송금 처리 로직을 수행합니다.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class VerificationTransferService {

	private final RemittanceTransactionRepository repo;
	private final VerificationDepositService verificationDepositService;

	/**
	 * 송금 검증 및 처리를 수행합니다.
	 *
	 * @param request gRPC 송금 요청
	 */
	public void processVerification(TransferRequest request, String txId) {


		try {
			log.info("송금 검증 처리 시작 - clientTxId: {}, fromAccount: {}, toAccount: {}",
				request.getTransactionId(), request.getFromAccount(), request.getToAccount());


			// 1. 금액 변환 및 검증
			BigDecimal amount = fromGrpcAmount(request.getAmount());

			// 2. 송금 명령 생성 및 실행
			RemittanceCommand command = createRemittanceCommand(request, txId, amount);
			verificationDepositService.remitVerification(command);

			log.info("송금 검증 처리 완료 - txId: {}", txId);

		} catch (RemittanceException e) {
			log.error("송금 검증 처리 중 비즈니스 오류 발생 - txId: {}, error: {}", txId, e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("송금 검증 처리 중 예상치 못한 오류 발생 - txId: {}", txId, e);
			throw new IllegalArgumentException(ErrorMessages.TRANSACTION_FALIED);
		}
	}

	/**
	 * RemittanceCommand 객체를 생성합니다.
	 */
	private RemittanceCommand createRemittanceCommand(TransferRequest request, String txId, BigDecimal amount) {
		return new RemittanceCommand(
			txId,
			request.getTransactionId(),
			request.getFromAccount(),
			request.getToAccount(),
			amount,
			request.getCurrency(),
			request.getMemo()
		);
	}

	public StatusResponse getStatus(StatusRequest request) {
		log.info("송금 상태 조회 요청 - transactionId: {}", request.getTransactionId());

		// 상태 조회 로직 수행
		RemittanceTransaction transaction = repo.findByClientTransactionId(request.getTransactionId())
			.orElseThrow(() -> new IllegalArgumentException(ErrorMessages.TRANSACTION_NOT_FOUND));

		StatusResponse response = StatusResponse.newBuilder()
			.setStatus(transaction.getStatus().name())
			.build();

		log.info("송금 상태 조회 완료 - transactionId: {}, status: {}", request.getTransactionId(), transaction.getStatus());
		return response;

	}
}
