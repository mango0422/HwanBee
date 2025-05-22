package baas.deposit.service;

import static baas.deposit.entity.CurrencyCode.*;
import static baas.deposit.util.DateTimeUtil.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.deposit.entity.Deposit;
import baas.deposit.entity.DepositStatus;
import baas.deposit.repository.AccountRepository;
import baas.deposit.repository.DepositRepository;
import baas.deposit.grpc.exception.ErrorMessages;

import baas.grpc.account.deposit.DepositRequest;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

/**
 * 입금 비즈니스 로직을 처리하는 서비스
 */
@Service
@RequiredArgsConstructor
public class DepositService {

	private final AccountRepository accountRepository;
	private final DepositRepository depositRepository;

	/**
	 * 입금을 처리합니다.
	 */
	@Transactional
	public void processDeposit(DepositRequest request, String depositId) {
		//return new Deposit(new BigDecimal(request.getAmount()),new BigDecimal(request.getAmount()),new BigDecimal(request.getAmount()));
		/*
		try {

			// 입금 금액을 BigDecimal로 변환
			BigDecimal amount = new BigDecimal(request.getAmount());

			// 잔액 업데이트
			updateAccountBalance(request.getAccountNumber(), amount);

			// 새로운 잔액 계산
			BigDecimal newBalance = currentBalance.add(amount);

			// 거래 기록 저장
			saveTransactionRecord(request, depositId, request.getAccountNumber(), amount);

			return new Deposit(newBalance, newBalance, amount);

		} catch (Exception e) {
			if (e instanceof DepositException) {
				throw e;
			}
			throw new IllegalArgumentException("입금 처리 중 오류가 발생했습니다: " + e.getMessage(), e);
		}

		 */
	}

	private void updateAccountBalance(String accountNumber, BigDecimal amount) {
		int updatedRows = accountRepository.increaseBalance(accountNumber, amount);
		if (updatedRows == 0) {
			throw new IllegalArgumentException(ErrorMessages.ACCOUNT_UPDATE_FAILED);
		}
	}

	private void saveTransactionRecord(DepositRequest request, String depositId, String accountNumber,
		BigDecimal amount) {
		Deposit deposit = Deposit.builder()
			.depositId(depositId)
			.accountNumber(accountNumber)
			.amount(amount)
			.currencyCode(fromCode(request.getCurrency()))
			.status(DepositStatus.SUCCESS)
			.parentTransactionId(request.getTransactionId())
			.purpose(request.getPurpose())
			.requesterSystem(request.getRequesterSystem())
			.errorMessage(null)
			.requestDatetime(toLocalDateTime(request.getRequestDatetime()))
				.build();

		depositRepository.save(deposit);
	}
}
