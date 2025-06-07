package baas.withdrawal.service;


import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.entity.fcy.FcyAccount;
import baas.accountdomain.entity.krw.KrwAccount;
import baas.accountdomain.repository.fcy.FcyAccountRepository;
import baas.accountdomain.repository.krw.KrwAccountRepository;
import baas.withdrawal.grpc.exception.ErrorMessages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 계좌별 출금 처리 서비스
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AccountWithdrawService {

	private final KrwAccountRepository krwAccountRepository;
	private final FcyAccountRepository fcyAccountRepository;

	/**
	 * 통화별 계좌 출 처리
	 *
	 * @param accountNumber 계좌번호
	 * @param currencyCode 통화코드
	 * @param amount 출금액
	 * @return 실제 처리된 계좌번호
	 */
	public String processAccountWithdraw(String accountNumber, CurrencyCode currencyCode, BigDecimal amount) {
		log.debug("계좌 출금 처리: accountNumber={}, currency={}, amount={}",
			accountNumber, currencyCode, amount);

		return switch (currencyCode) {
			case KRW -> processKrwAccountWithdraw(accountNumber, amount);
			case USD, EUR, JPY, CNY, VND, INR -> processFcyAccountWithdraw(accountNumber, currencyCode, amount);
			default -> throw new IllegalArgumentException(
				ErrorMessages.CURRENCY_NOT_SUPPORTED);
		};
	}



	/**
	 * KRW 계좌 출금 처리
	 */
	@Transactional(transactionManager = "krwTransactionManager")
	private String processKrwAccountWithdraw(String accountNumber, BigDecimal amount) {
		KrwAccount account = krwAccountRepository.findByAccountNumber(accountNumber)
			.orElseThrow(() -> {
				log.warn("KRW 계좌를 찾을 수 없음: accountNumber={}", accountNumber);
				return new  IllegalArgumentException(ErrorMessages.ACCOUNT_NOT_FOUND);
			});

		// 잔액 업데이트
		account.debit(amount);
		krwAccountRepository.save(account);

		log.debug("KRW 계좌 출금 완료: accountNumber={}, amount={}", accountNumber, amount);
		return account.getAccountNumber();
	}

	/**
	 * FCY 계좌  처리
	 */
	@Transactional(transactionManager = "fcyTransactionManager")
	private String processFcyAccountWithdraw(String accountNumber, CurrencyCode currencyCode, BigDecimal amount) {
		FcyAccount account = fcyAccountRepository.findByAccountNumberAndCurrencyCode(accountNumber, currencyCode)
			.orElseThrow(() -> {
				log.warn("FCY 계좌를 찾을 수 없음: accountNumber={}, currency={}", accountNumber, currencyCode);
				return new IllegalArgumentException(ErrorMessages.ACCOUNT_NOT_FOUND);
			});

		// 잔액 업데이트
		account.credit(amount);
		fcyAccountRepository.save(account);

		log.debug("FCY 계좌 출 완료: accountNumber={}, currency={}, amount={}",
			accountNumber, currencyCode, amount);
		return account.getAccountNumber();
	}

	public String processCompensateWithdraw(String accountNumber, CurrencyCode currencyCode, BigDecimal amount) {
		log.debug("계좌 출금 처리: accountNumber={}, currency={}, amount={}",
			accountNumber, currencyCode, amount);

		return switch (currencyCode) {
			case KRW -> processKrwAccountCompensateWithdraw(accountNumber, amount);
			case USD, EUR, JPY, CNY, VND, INR -> processFcyAccountCompensateWithdraw(accountNumber, currencyCode, amount);
			default -> throw new IllegalArgumentException(
				ErrorMessages.CURRENCY_NOT_SUPPORTED);
		};
	}


	/**
	 * KRW 계좌 출금 보상 처리
	 */
	@Transactional(transactionManager = "krwTransactionManager")
	private String processKrwAccountCompensateWithdraw(String accountNumber, BigDecimal amount) {

		KrwAccount account = krwAccountRepository.findByAccountNumber(accountNumber)
			.orElseThrow(() -> {
				log.warn("KRW 계좌를 찾을 수 없음: accountNumber={}", accountNumber);
				return new IllegalArgumentException(ErrorMessages.ACCOUNT_NOT_FOUND);
			});

		// 잔액 업데이트
		account.credit(amount);
		krwAccountRepository.save(account);

		log.debug("KRW 계좌 출금 보상 완료: accountNumber={}, amount={}", accountNumber, amount);
		return account.getAccountNumber();
	}

	@Transactional(transactionManager = "fcyTransactionManager")
	/**
	 * FCY 계좌 출금 보상 처리
	 */
	private String processFcyAccountCompensateWithdraw(String accountNumber, CurrencyCode currencyCode, BigDecimal amount) {
		FcyAccount account = fcyAccountRepository.findByAccountNumberAndCurrencyCode(accountNumber, currencyCode)
			.orElseThrow(() -> {
				log.warn("FCY 계좌를 찾을 수 없음: accountNumber={}, currency={}", accountNumber, currencyCode);
				return new IllegalArgumentException(ErrorMessages.ACCOUNT_NOT_FOUND);
			});

		// 잔액 업데이트
		account.debit(amount);
		fcyAccountRepository.save(account);

		log.debug("FCY 계좌 출금 보상 완료: accountNumber={}, currency={}, amount={}",
			accountNumber, currencyCode, amount);
		return account.getAccountNumber();
	}


}
