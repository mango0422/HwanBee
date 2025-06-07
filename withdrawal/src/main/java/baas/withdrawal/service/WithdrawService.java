package baas.withdrawal.service;

import static baas.accountdomain.entity.common.CurrencyCode.*;
import static baas.withdrawal.util.AmountConverter.*;
import static baas.withdrawal.util.DateTimeUtil.*;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.global.exception.account.AccountNotFoundException;
import baas.accountdomain.global.exception.currency.CurrencyNotSupportedException;
import baas.grpc.account.withdrawal.CompensateWithdrawRequest;
import baas.grpc.account.withdrawal.WithdrawRequest;
import baas.withdrawal.entity.Withdrawal;
import baas.withdrawal.entity.WithdrawalStatus;
import baas.withdrawal.grpc.service.WithdrawalRequestValidator;
import baas.withdrawal.repository.WithdrawalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 출금 비즈니스 로직을 처리하는 서비스
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class WithdrawService {

	private final WithdrawalRepository withdrawalRepository;
	private final AccountWithdrawService accountWithdrawService;

	private final WithdrawalRequestValidator withdrawRequestValidator;

	/**
	 * 출금을 처리합니다.
	 *
	 * @param request gRPC 출금 요청
	 * @param withdrawId 출금 거래 ID
	 * @throws IllegalArgumentException 필수 파라미터 누락 시
	 * @throws AccountNotFoundException 계좌를 찾을 수 없을 때
	 * @throws CurrencyNotSupportedException 지원하지 않는 통화일 때
	 */
	@Transactional
	public void processWithdraw(WithdrawRequest request, String withdrawId) {
		log.info("출금 처리 시작: withdrawId={}, accountNumber={}, amount={}, currency={}",
			withdrawId, request.getAccountNumber(), request.getAmount(), request.getCurrency());

		try {
			// 1. 요청 검증
			withdrawRequestValidator.validate(request);

			// 2. 통화 및 금액 변환
			CurrencyCode currencyCode = fromCodeForGrpc(request.getCurrency());
			BigDecimal amount = fromGrpcAmount(request.getAmount());

			// 3. 계좌별 출금 처리
			String accountNumber = accountWithdrawService.processAccountWithdraw(
				request.getAccountNumber(), currencyCode, amount);

			// 4. 거래 기록 저장
			saveWithdrawRecord(request, withdrawId, accountNumber, amount, currencyCode, WithdrawalStatus.SUCCESS);

			log.info("출금 처리 완료: withdrawId={}, accountNumber={}, amount={}",
				withdrawId, accountNumber, amount);

		} catch (Exception e) {
			log.error("출금 처리 실패: withdrawId={}, error={}", withdrawId, e.getMessage(), e);
			handleWithdrawIdFailure(request, withdrawId, e);
			throw e;
		}
	}

	/**
	 * 출금 기록 저장 (성공)
	 */
	@Transactional(transactionManager = "withdrawalTransactionManager")
	private void saveWithdrawRecord(WithdrawRequest request, String withdrawId, String accountNumber,
		BigDecimal amount, CurrencyCode currencyCode, WithdrawalStatus status) {
		saveWithdrawRecord(request, withdrawId, accountNumber, amount, currencyCode, status, null);
	}

	/**
	 * 출금 실패 처리
	 */
	private void handleWithdrawIdFailure(WithdrawRequest request, String withdrawId, Exception error) {
		try {
			CurrencyCode currencyCode = Optional.ofNullable(request.getCurrency())
				.filter(c -> !c.trim().isEmpty())
				.map(CurrencyCode::fromCodeForGrpc)
				.orElse(null);

			BigDecimal amount = request.getAmount() > 0 ? fromGrpcAmount(request.getAmount()) : BigDecimal.ZERO;

			saveWithdrawRecord(request, withdrawId, request.getAccountNumber(),
				amount, currencyCode, WithdrawalStatus.FAILED, error.getMessage());

		} catch (Exception saveError) {
			log.error("출금 실패 기록 저장 중 오류 발생: withdrawId={}", withdrawId, saveError);
		}
	}

	/**
	 * 출금 기록 저장 (실패 포함)
	 */
	@Transactional(transactionManager ="withdrawalTransactionManager")
	public void saveWithdrawRecord(WithdrawRequest request, String withdrawId, String accountNumber,
		BigDecimal amount, CurrencyCode currencyCode, WithdrawalStatus status,
		String errorMessage) {
		try {
			Withdrawal withdrawal = Withdrawal.builder()
				.withdrawalId(withdrawId)
				.accountNumber(accountNumber)
				.amount(amount)
				.currencyCode(currencyCode)
				.status(status)
				.parentTransactionId(request.getTransactionId())
				.purpose(request.getPurpose())
				.requesterSystem(request.getRequesterSystem())
				.errorMessage(errorMessage)
				.requestDatetime(toLocalDateTime(request.getRequestDatetime()))
				.build();

			withdrawalRepository.save(withdrawal);

			log.debug("출금 기록 저장 완료: withdrawId={}, status={}", withdrawId, status);

		} catch (Exception e) {
			log.error("출금 기록 저장 실패: withdrawId={}", withdrawId, e);
			// 기록 저장 실패는 재던지지 않음 (비즈니스 로직 실패가 아니므로)
		}
	}

	/*
	 보상 트랜잭션
	 */
	public void compensateWithdraw(CompensateWithdrawRequest request, String withdrawId) {
		log.info("보상 출금 처리 시작: withdrawId={}, accountNumber={}, amount={}, currency={}",
			withdrawId, request.getAccountNumber(), request.getAmount(), request.getCurrency());

		try {

			// 0. 유효한 거래 ID인지 확인
			if (!existsByTransactionId(request.getTransactionId())) {
				log.warn("없는 거래 ID: {}", request.getTransactionId());
				throw new IllegalArgumentException("존재하지 않는 거래 ID입니다: " + request.getTransactionId());
			}
			// 1. 요청 검증
			withdrawRequestValidator.validate(request);

			// 2. 통화 및 금액 변환
			CurrencyCode currencyCode = fromCodeForGrpc(request.getCurrency());
			BigDecimal amount = fromGrpcAmount(request.getAmount());

			// 3. 계좌별 보상 출금 처리
			String accountNumber = accountWithdrawService.processCompensateWithdraw(
				request.getAccountNumber(), currencyCode, amount);

			// 4. 거래 기록 저장
			saveWithdrawCompensateRecord(request, withdrawId, accountNumber, amount, currencyCode, WithdrawalStatus.COMPENSATED);

			log.info("보상 출금 처리 완료: withdrawId={}, accountNumber={}, amount={}",
				withdrawId, accountNumber, amount);

		} catch (Exception e) {
			log.error("보상 출금 처리 실패: withdrawId={}, error={}", withdrawId, e.getMessage(), e);
			handleWithdrawIdCompensateFailure(request, withdrawId, e);
			throw e;
		}
	}

	/**
	 * 거래 ID가 이미 존재하는지 확인
	 */
	@Transactional(transactionManager = "withdrawalTransactionManager", readOnly = true)
	private boolean existsByTransactionId(String transactionId) {
		log.debug("출금 기록 조회: transactionId={}", transactionId);
		return withdrawalRepository.existsByParentTransactionId(transactionId);
	}

	@Transactional(transactionManager = "withdrawalTransactionManager")
	private void saveWithdrawCompensateRecord(CompensateWithdrawRequest request, String withdrawId, String accountNumber,
		BigDecimal amount, CurrencyCode currencyCode, WithdrawalStatus status) {
		saveWithdrawCompensateRecord(request, withdrawId, accountNumber, amount, currencyCode, status, null);
	}


	/**
	 * 보상 기록 저장 (성공/실패)
	 */
	@Transactional(transactionManager ="withdrawalTransactionManager")
	public void saveWithdrawCompensateRecord(CompensateWithdrawRequest request, String withdrawId, String accountNumber,
		BigDecimal amount, CurrencyCode currencyCode, WithdrawalStatus status,
		String errorMessage) {
		try {
			Withdrawal withdrawal = Withdrawal.builder()
				.withdrawalId(withdrawId)
				.accountNumber(accountNumber)
				.amount(amount)
				.currencyCode(currencyCode)
				.status(status)
				.parentTransactionId(request.getTransactionId())
				.purpose(request.getPurpose())
				.requesterSystem(request.getRequesterSystem())
				.errorMessage(errorMessage)
				.requestDatetime(toLocalDateTime(request.getRequestDatetime()))
				.build();

			withdrawalRepository.save(withdrawal);

			log.debug("출금 기록 저장 완료: withdrawId={}, status={}", withdrawId, status);

		} catch (Exception e) {
			log.error("출금 기록 저장 실패: withdrawId={}", withdrawId, e);
			// 기록 저장 실패는 재던지지 않음 (비즈니스 로직 실패가 아니므로)
		}
	}

	private void handleWithdrawIdCompensateFailure(CompensateWithdrawRequest request, String withdrawId, Exception error) {
		try {
			CurrencyCode currencyCode = Optional.ofNullable(request.getCurrency())
				.filter(c -> !c.trim().isEmpty())
				.map(CurrencyCode::fromCodeForGrpc)
				.orElse(null);

			BigDecimal amount = request.getAmount() > 0 ? fromGrpcAmount(request.getAmount()) : BigDecimal.ZERO;

			saveWithdrawCompensateRecord(request, withdrawId, request.getAccountNumber(),
				amount, currencyCode, WithdrawalStatus.FAILED, error.getMessage());

		} catch (Exception saveError) {
			log.error("출금 실패 기록 저장 중 오류 발생: withdrawId={}", withdrawId, saveError);
		}
	}
}
