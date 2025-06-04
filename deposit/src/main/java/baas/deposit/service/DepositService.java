package baas.deposit.service;

import static baas.accountdomain.entity.common.CurrencyCode.*;
import static baas.deposit.util.AmountConverter.fromGrpcAmount;
import static baas.deposit.util.DateTimeUtil.toLocalDateTime;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.global.exception.account.AccountNotFoundException;
import baas.accountdomain.global.exception.currency.CurrencyNotSupportedException;
import baas.deposit.entity.Deposit;
import baas.deposit.entity.DepositStatus;
import baas.deposit.grpc.service.DepositRequestValidator;
import baas.deposit.repository.DepositRepository;
import baas.grpc.account.deposit.DepositRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 입금 비즈니스 로직을 처리하는 서비스
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class DepositService {

	private final DepositRepository depositRepository;
	private final AccountDepositService accountDepositService;
	private final DepositRequestValidator depositRequestValidator;

	/**
	 * 입금을 처리합니다.
	 *
	 * @param request gRPC 입금 요청
	 * @param depositId 입금 거래 ID
	 * @throws IllegalArgumentException 필수 파라미터 누락 시
	 * @throws AccountNotFoundException 계좌를 찾을 수 없을 때
	 * @throws CurrencyNotSupportedException 지원하지 않는 통화일 때
	 */
	public void processDeposit(DepositRequest request, String depositId) {
		log.info("입금 처리 시작: depositId={}, accountNumber={}, amount={}, currency={}",
			depositId, request.getAccountNumber(), request.getAmount(), request.getCurrency());

		try {
			// 1. 요청 검증
			depositRequestValidator.validate(request);

			// 2. 통화 및 금액 변환
			CurrencyCode currencyCode = fromCodeForGrpc(request.getCurrency());
			BigDecimal amount = fromGrpcAmount(request.getAmount());

			// 3. 계좌별 입금 처리
			String accountNumber = accountDepositService.processAccountDeposit(
				request.getAccountNumber(), currencyCode, amount);

			// 4. 거래 기록 저장
			saveDepositRecord(request, depositId, accountNumber, amount, currencyCode, DepositStatus.SUCCESS);

			log.info("입금 처리 완료: depositId={}, accountNumber={}, amount={}",
				depositId, accountNumber, amount);

		} catch (Exception e) {
			log.error("입금 처리 실패: depositId={}, error={}", depositId, e.getMessage(), e);
			handleDepositFailure(request, depositId, e);
			throw e;
		}
	}

	/**
	 * 입금 실패 처리
	 */
	private void handleDepositFailure(DepositRequest request, String depositId, Exception error) {
		try {
			CurrencyCode currencyCode = Optional.ofNullable(request.getCurrency())
				.filter(c -> !c.trim().isEmpty())
				.map(CurrencyCode::fromCodeForGrpc)
				.orElse(null);

			BigDecimal amount = request.getAmount() > 0 ? fromGrpcAmount(request.getAmount()) : BigDecimal.ZERO;

			saveDepositRecord(request, depositId, request.getAccountNumber(),
				amount, currencyCode, DepositStatus.FAILED, error.getMessage());

		} catch (Exception saveError) {
			log.error("입금 실패 기록 저장 중 오류 발생: depositId={}", depositId, saveError);
		}
	}

	/**
	 * 입금 기록 저장 (성공)
	 */
	@Transactional(transactionManager = "depositTransactionManager")
	private void saveDepositRecord(DepositRequest request, String depositId, String accountNumber,
		BigDecimal amount, CurrencyCode currencyCode, DepositStatus status) {
		saveDepositRecord(request, depositId, accountNumber, amount, currencyCode, status, null);
	}

	/**
	 * 입금 기록 저장 (실패 포함)
	 */
	@Transactional(transactionManager = "depositTransactionManager")
	public void saveDepositRecord(DepositRequest request, String depositId, String accountNumber,
		BigDecimal amount, CurrencyCode currencyCode, DepositStatus status,
		String errorMessage) {
		try {
			Deposit deposit = Deposit.builder()
				.depositId(depositId)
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

			depositRepository.save(deposit);

			log.debug("입금 기록 저장 완료: depositId={}, status={}", depositId, status);

		} catch (Exception e) {
			log.error("입금 기록 저장 실패: depositId={}", depositId, e);
			// 기록 저장 실패는 재던지지 않음 (비즈니스 로직 실패가 아니므로)
		}
	}
}
