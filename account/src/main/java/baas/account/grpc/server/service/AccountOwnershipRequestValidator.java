package baas.account.grpc.server.service;

import static baas.accountdomain.entity.common.CurrencyCode.*;

import org.springframework.stereotype.Component;

import baas.account.grpc.server.exception.ErrorMessages;
import baas.grpc.account.accountownership.CheckOwnershipRequest;


/**
 * 계좌 소유주 검증을 담당하는 클래스
 */
@Component
public class AccountOwnershipRequestValidator {

	/**
	 * 요청의 유효성을 검사합니다.
	 *
	 * @param request 검사할 요청 객체
	 * @throws IllegalArgumentException 유효하지 않은 요청인 경우
	 */
	public void validate(CheckOwnershipRequest request) {
		validateUserId(request.getUserId());
		validateAccountNumber(request.getAccountNumber());
		validateCurrency(request.getCurrencyCode());
	}

	private void validateUserId(Long userId) {
		if (userId == null) {
			throw new IllegalArgumentException(ErrorMessages.USER_ID_REQUIRED);
		}
	}

	private void validateAccountNumber(String accountNumber) {
		if (accountNumber == null || accountNumber.trim().isEmpty()) {
			throw new IllegalArgumentException(ErrorMessages.ACCOUNT_NUMBER_REQUIRED);
		}
	}

	private void validateCurrency(String currency) {
		if (currency == null || currency.trim().isEmpty()) {
			throw new IllegalArgumentException(ErrorMessages.CURRENCY_CODE_REQUIRED);
		}

		// 통화 코드 형식 검증 (예: KRW, USD 등)
		fromCodeForGrpc(currency);
	}
}

