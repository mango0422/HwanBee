package baas.withdrawal.grpc.service;

import static baas.accountdomain.entity.common.CurrencyCode.*;

import org.springframework.stereotype.Component;

import baas.grpc.account.withdrawal.CompensateWithdrawRequest;
import baas.grpc.account.withdrawal.WithdrawRequest;
import baas.withdrawal.grpc.exception.ErrorMessages;

/**
 * 입금 요청 검증을 담당하는 클래스
 */
@Component
public class WithdrawalRequestValidator {

	/**
	 * 요청의 유효성을 검사합니다.
	 *
	 * @param request 검사할 요청 객체
	 * @throws IllegalArgumentException 유효하지 않은 요청인 경우
	 */
	public void validate(WithdrawRequest request) {
		validateTransactionId(request.getTransactionId());
		validateAccountNumber(request.getAccountNumber());
		validateAmount(request.getAmount());
		validateCurrency(request.getCurrency());
	}

	public void validate(CompensateWithdrawRequest request) {
		validateTransactionId(request.getTransactionId());
		validateAccountNumber(request.getAccountNumber());
		validateAmount(request.getAmount());
		validateCurrency(request.getCurrency());
	}

	private void validateTransactionId(String transactionId) {
		if (transactionId == null || transactionId.trim().isEmpty()) {
			throw new IllegalArgumentException(ErrorMessages.TRANSACTION_ID_REQUIRED);
		}
	}

	private void validateAccountNumber(String accountNumber) {
		if (accountNumber == null || accountNumber.trim().isEmpty()) {
			throw new IllegalArgumentException(ErrorMessages.ACCOUNT_NUMBER_REQUIRED);
		}
	}

	private void validateAmount(long amount) {
		if (amount < 0) {
			throw new IllegalArgumentException(ErrorMessages.AMOUNT_MUST_BE_POSITIVE);
		}
	}

	private void validateCurrency(String currency) {
		if (currency == null || currency.trim().isEmpty()) {
			throw new IllegalArgumentException(ErrorMessages.CURRENCY_CODE_REQUIRED);
		}

		// 통화 코드 형식 검증 (예: KRW, USD 등)
		fromCodeForGrpc(currency);
	}

	public void validateCompensate(CompensateWithdrawRequest request) {
	}
}

