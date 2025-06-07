package baas.remittance.server.grpc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.grpc.account.deposit.DepositResponse;
import baas.infra.core.EventPublisher;
import baas.remittance.client.grpc.DepositGrpcClient;
import baas.remittance.config.RemittanceProperties;
import baas.remittance.entity.Currency;
import baas.remittance.entity.RemittanceStatus;
import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.global.exception.RemittanceException;
import baas.remittance.repository.RemittanceTransactionRepository;
import baas.remittance.service.cache.RemittanceCache;
import baas.remittance.service.command.RemittanceCommand;
import baas.remittance.service.event.RemittanceEvent;
import baas.remittance.service.orchestration.RemittanceStatusUpdater;
import baas.remittance.service.orchestration.StepEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 검증용 입금 서비스
 * 0원 송금을 통한 계좌 검증 처리를 담당
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VerificationDepositService {

	private final EventPublisher<RemittanceEvent> eventPublisher; // KafkaEventPublisher 빈
	private final RemittanceCache remittanceCache;                // Redis 캐시
	private final RemittanceTransactionRepository repo;           // JPA
	private final RemittanceStatusUpdater statusUpdater;          // 상태 전이 헬퍼
	private final RemittanceProperties props;                     // TTL 값을 불러오기 위해 추가
	private final DepositGrpcClient depositGrpc;

	/**
	 * 검증용 송금 처리 (메인 진입점)
	 * 0원 송금을 통해 계좌 유효성을 검증
	 *
	 * @param cmd 송금 명령
	 */
	@Transactional(transactionManager = "transactionManager")
	public void remitVerification(RemittanceCommand cmd) {
		// 1. 송금 트랜잭션 초기화
		initializeRemittanceTransaction(cmd);

		try {
			// 2. 입금 처리 (검증용이므로 출금 생략)
			processVerificationDeposit(cmd);

			// 3. 최종 완료 처리
			completeVerificationRemittance(cmd);

		} catch (Exception e) {
			// 4. 실패 처리
			handleRemittanceFailure(cmd, e);
			throw e;
		}
	}

	/**
	 * 송금 트랜잭션 초기화
	 * 중복 거래 체크 및 초기 상태 설정
	 *
	 * @param cmd 송금 명령
	 */
	private void initializeRemittanceTransaction(RemittanceCommand cmd) {
		log.info("송금 트랜잭션 초기화 시작: txId={}", cmd.transactionId());

		// 1. Idempotency 체크 - 중복 거래 방지
		if (remittanceCache.existsTx(cmd.clientTransactionId())) {
			log.warn("중복 거래 감지: clientTxId={}", cmd.clientTransactionId());
			throw new RemittanceException.DuplicateTransactionException();
		}

		// 2. DB 저장 (status=PENDING)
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

		// 3. Redis 캐시 저장 - TTL 설정으로 자동 만료
		remittanceCache.saveTx(cmd.clientTransactionId(), props.getIdempotencyTtl().getSeconds());

		log.info("송금 트랜잭션 초기화 완료: txId={}", cmd.transactionId());
	}

	/**
	 * 검증용 입금 처리
	 * 0원 입금을 통해 계좌 유효성 검증
	 *
	 * @param cmd 송금 명령
	 */
	private void processVerificationDeposit(RemittanceCommand cmd) {
		log.info("검증용 입금 처리 시작: txId={}, toAccount={}, amount={}",
			cmd.transactionId(), cmd.toAccountNumber(), cmd.amount());

		// 1. 상태 변경: PENDING → DEPOSIT_PROCESSING
		statusUpdater.advance(cmd.transactionId(), cmd.clientTransactionId(), StepEvent.DEPOSIT_REQUESTED);

		// 2. 입금 서비스 호출 (실제 계좌 유효성 검증)
		DepositResponse dr = depositGrpc.deposit(
			cmd.transactionId(),
			cmd.toAccountNumber(),
			cmd.amount(),
			cmd.currency()
		);

		// 3. 입금 결과 검증
		if (!dr.getSuccess()) {
			log.error("검증용 입금 실패: txId={}, message={}", cmd.transactionId(), dr.getResultMessage());
			throw new IllegalStateException("입금 실패: " + dr.getResultMessage());
		}

		// 4. 상태 변경: DEPOSIT_PROCESSING → SUCCESS (검증용이므로 바로 성공)
		statusUpdater.advance(cmd.transactionId(), cmd.clientTransactionId(), StepEvent.SAGA_SUCCEEDED);

		log.info("검증용 입금 처리 완료: txId={}, depositId={}", cmd.transactionId(), dr.getTransactionId());
	}

	/**
	 * 검증용 송금 완료 처리
	 * 캐시 정리 및 최종 로깅
	 *
	 * @param cmd 송금 명령
	 */
	private void completeVerificationRemittance(RemittanceCommand cmd) {
		log.info("검증용 송금 완료 처리 시작: txId={}", cmd.transactionId());

		// 1. 성공 시 캐시에서 제거 (메모리 절약)
		remittanceCache.delete(cmd.clientTransactionId());

		log.info("검증용 송금 트랜잭션 완료: txId={}", cmd.transactionId());
	}

	/**
	 * 송금 실패 처리
	 * 상태 업데이트 및 캐시 정리
	 *
	 * @param cmd 송금 명령
	 * @param originalException 원본 예외
	 */
	private void handleRemittanceFailure(RemittanceCommand cmd, Exception originalException) {
		log.error("송금 실패 처리 시작: txId={}, error={}", cmd.transactionId(), originalException.getMessage());

		try {
			// 1. 상태 변경: 현재상태 → FAILED
			statusUpdater.advance(cmd.transactionId(), cmd.clientTransactionId(), StepEvent.SAGA_FAILED);
			log.info("실패 상태 업데이트 완료: txId={}", cmd.transactionId());

		} catch (Exception statusUpdateException) {
			log.error("상태 업데이트 실패: txId={}, error={}",
				cmd.transactionId(), statusUpdateException.getMessage());
		}

		// 2. 실패 시에도 캐시에서 제거 (재시도 허용)
		try {
			remittanceCache.delete(cmd.clientTransactionId());
			log.info("실패 시 캐시 정리 완료: txId={}", cmd.transactionId());
		} catch (Exception cacheException) {
			log.error("캐시 정리 실패: txId={}, error={}",
				cmd.transactionId(), cacheException.getMessage());
		}

		log.error("송금 처리 최종 실패: txId={}, originalError={}",
			cmd.transactionId(), originalException.getMessage());
	}
}
