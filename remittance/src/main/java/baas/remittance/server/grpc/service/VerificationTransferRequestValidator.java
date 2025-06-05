package baas.remittance.server.grpc.service;



import static baas.remittance.entity.Currency.*;

import org.springframework.stereotype.Component;

import baas.grpc.account.verification.TransferRequest;
import baas.remittance.server.grpc.exception.ErrorMessages;

/**
 * 0원 송금 요청의 유효성 검증을 담당하는 클래스
 */
@Component
public class VerificationTransferRequestValidator {

	/**
	 * 요청의 유효성을 검사합니다.
	 *
	 * @param request 검사할 요청 객체
	 * @throws IllegalArgumentException 유효하지 않은 요청인 경우
	 */
	public void validate(TransferRequest request) {
		validateTransactionId(request.getTransactionId());
		validateFromAccount(request.getFromAccount());
		validateToAccount(request.getToAccount());
		validateCurrency(request.getCurrency());
		validateMemo(request.getMemo());
	}

	private void validateTransactionId(String transactionId) {
		if (transactionId == null || transactionId.trim().isEmpty()) {
			throw new IllegalArgumentException(ErrorMessages.TRANSACTION_ID_REQUIRED);
		}
	}

	private void validateFromAccount(String fromAccount) {
		if (fromAccount == null || fromAccount.trim().isEmpty()) {
			throw new IllegalArgumentException(ErrorMessages.ACCOUNT_NUMBER_REQUIRED); // 필요시 FROM_ACCOUNT_REQUIRED로 커스터마이징
		}
	}

	private void validateToAccount(String toAccount) {
		if (toAccount == null || toAccount.trim().isEmpty()) {
			throw new IllegalArgumentException(ErrorMessages.ACCOUNT_NUMBER_REQUIRED); // 필요시 TO_ACCOUNT_REQUIRED로 분리 가능
		}
	}

	private void validateCurrency(String currency) {
		if (currency == null || currency.trim().isEmpty()) {
			throw new IllegalArgumentException(ErrorMessages.CURRENCY_CODE_REQUIRED);
		}

		fromCodeForGrpc(currency); // 유효하지 않으면 예외 발생
	}

	private void validateMemo(String memo) {
		if (memo == null || memo.trim().isEmpty()) {
			throw new IllegalArgumentException(ErrorMessages.MEMO_REQUIRED);
		}
	}
}
