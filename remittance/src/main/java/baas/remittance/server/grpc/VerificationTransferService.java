package baas.remittance.server.grpc;


import static baas.remittance.global.util.AmountConverter.fromGrpcAmount;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.grpc.account.deposit.DepositResponse;
import baas.grpc.account.verification.StatusRequest;
import baas.grpc.account.verification.StatusResponse;
import baas.grpc.account.verification.TransferRequest;
import baas.infra.core.EventPublisher;
import baas.remittance.client.grpc.DepositGrpcClient;
import baas.remittance.config.RemittanceProperties;
import baas.remittance.entity.Currency;
import baas.remittance.entity.RemittanceStatus;
import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.global.exception.RemittanceException;
import baas.remittance.repository.RemittanceTransactionRepository;
import baas.remittance.server.grpc.exception.ErrorMessages;
import baas.remittance.service.RemittanceTxService;
import baas.remittance.service.cache.RemittanceCache;
import baas.remittance.service.command.RemittanceCommand;
import baas.remittance.service.event.RemittanceEvent;
import baas.remittance.service.orchestration.RemittanceStatusUpdater;
import baas.remittance.service.orchestration.StepEvent;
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

	private final EventPublisher<RemittanceEvent> eventPublisher;
	private final RemittanceCache remittanceCache;
	private final RemittanceProperties properties;
	private final RemittanceTransactionRepository repo;           // JPA
	private final DepositGrpcClient depositGrpc;
	private final RemittanceTxService txService;
	private final RemittanceStatusUpdater updater;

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
			remit(command);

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

	/**
	 * 송금을 실행합니다.
	 *
	 * @param cmd 송금 명령
	 */
	@Transactional(transactionManager = "remitChainedTx")
	public void remit(RemittanceCommand cmd) {
		try {
			log.info("송금 실행 시작 - txId: {}, clientTxId: {}", cmd.transactionId(), cmd.clientTransactionId());

			// 1. 중복 거래 체크 (Idempotency)
			checkDuplicateTransaction(cmd.clientTransactionId());

			// 2. 캐시에 거래 정보 저장
			cacheTransactionInfo(cmd);

			// 3. DB에 거래 정보 저장
			saveRemittanceTransaction(cmd);

			// 4. 이벤트 발행
			//publishRemittanceEvent(cmd);

			updater.advance(cmd.transactionId(), cmd.clientTransactionId(), StepEvent.DEPOSIT_REQUESTED);

			txService.markDepositProcessing(cmd.transactionId());
			DepositResponse dr = depositGrpc.deposit(cmd.transactionId(),cmd.toAccountNumber(), cmd.amount(), cmd.currency());

			if (!dr.getSuccess()) throw new IllegalStateException("Deposit failed");
			txService.markDeposited(cmd.transactionId());   // DEPOSITED 이벤트 발행


			log.info("송금 실행 완료 - txId: {}", cmd.transactionId());

		} catch (RemittanceException e) {
			log.error("송금 실행 중 비즈니스 오류 - txId: {}, error: {}", cmd.transactionId(), e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("송금 실행 중 예상치 못한 오류 - txId: {}", cmd.transactionId(), e);
			throw new IllegalArgumentException(ErrorMessages.TRANSACTION_FALIED);
		}
	}

	private void saveRemittanceTransaction(RemittanceCommand cmd) {
		RemittanceTransaction tx = RemittanceTransaction.builder()
			.transactionId(cmd.transactionId())
			.clientTransactionId(cmd.clientTransactionId())
			.fromAccountNumber(cmd.fromAccountNumber())
			.toAccountNumber(cmd.toAccountNumber())
			.amount(cmd.amount())
			.currency(Currency.valueOf(cmd.currency()))
			.description(cmd.description())
			.status(RemittanceStatus.PENDING)
			.build();
		repo.save(tx);
	}

	/**
	 * 중복 거래를 체크합니다.
	 */
	private void checkDuplicateTransaction(String clientTransactionId) {
		if (remittanceCache.existsTx(clientTransactionId)) {
			throw new IllegalArgumentException(ErrorMessages.COMPLETED_TRANSATION_ID);
		}
	}

	/**
	 * 캐시에 거래 정보를 저장합니다.
	 */
	private void cacheTransactionInfo(RemittanceCommand cmd) {
		long ttlSeconds = properties.getIdempotencyTtl().getSeconds();
		remittanceCache.saveTx(cmd.clientTransactionId(), ttlSeconds);
		log.debug("거래 정보 캐시 저장 완료 - clientTxId: {}, ttl: {}초", cmd.clientTransactionId(), ttlSeconds);
	}


	/**
	 * 송금 이벤트를 발행합니다.
	 */
	private void publishRemittanceEvent(RemittanceCommand cmd) {
		RemittanceEvent event = new RemittanceEvent(
			cmd.transactionId(),
			cmd.clientTransactionId(),
			RemittanceStatus.PENDING.name(),
			cmd.fromAccountNumber(),
			cmd.toAccountNumber(),
			cmd.amount(),
			cmd.currency()
		);

		eventPublisher.publish("remittance.status", event);
		log.debug("송금 이벤트 발행 완료 - txId: {}", cmd.transactionId());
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
