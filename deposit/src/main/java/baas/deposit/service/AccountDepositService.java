package baas.deposit.service;


import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.entity.fcy.FcyAccount;
import baas.accountdomain.entity.krw.KrwAccount;
import baas.accountdomain.repository.fcy.FcyAccountRepository;
import baas.accountdomain.repository.krw.KrwAccountRepository;
import baas.deposit.grpc.exception.ErrorMessages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 계좌별 입금 처리 서비스
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AccountDepositService {

	private final KrwAccountRepository krwAccountRepository;
	private final FcyAccountRepository fcyAccountRepository;

	/**
	 * 통화별 계좌 입금 처리
	 *
	 * @param accountNumber 계좌번호
	 * @param currencyCode 통화코드
	 * @param amount 입금액
	 * @return 실제 처리된 계좌번호
	 */
	public String processAccountDeposit(String accountNumber, CurrencyCode currencyCode, BigDecimal amount) {
		log.debug("계좌 입금 처리: accountNumber={}, currency={}, amount={}",
			accountNumber, currencyCode, amount);

		return switch (currencyCode) {
			case KRW -> processKrwAccountDeposit(accountNumber, amount);
			case USD, EUR, JPY, CNY, VND, INR -> processFcyAccountDeposit(accountNumber, currencyCode, amount);
			default -> throw new IllegalArgumentException(
				ErrorMessages.CURRENCY_NOT_SUPPORTED);
		};
	}

	/**
	 * KRW 계좌 입금 처리
	 */
	@Transactional(transactionManager = "krwTransactionManager")
	private String processKrwAccountDeposit(String accountNumber, BigDecimal amount) {
		KrwAccount account = krwAccountRepository.findByAccountNumber(accountNumber)
			.orElseThrow(() -> {
				log.warn("KRW 계좌를 찾을 수 없음: accountNumber={}", accountNumber);
				return new  IllegalArgumentException(ErrorMessages.ACCOUNT_NOT_FOUND);
			});

		// 잔액 업데이트
		account.credit(amount);
		krwAccountRepository.save(account);

		log.debug("KRW 계좌 입금 완료: accountNumber={}, amount={}", accountNumber, amount);
		return account.getAccountNumber();
	}

	/**
	 * FCY 계좌 입금 처리
	 */
	@Transactional(transactionManager = "fcyTransactionManager")
	private String processFcyAccountDeposit(String accountNumber, CurrencyCode currencyCode, BigDecimal amount) {
		FcyAccount account = fcyAccountRepository.findByAccountNumberAndCurrencyCode(accountNumber, currencyCode)
			.orElseThrow(() -> {
				log.warn("FCY 계좌를 찾을 수 없음: accountNumber={}, currency={}", accountNumber, currencyCode);
				return new IllegalArgumentException(ErrorMessages.ACCOUNT_NOT_FOUND);
			});

		// 잔액 업데이트
		account.credit(amount);
		fcyAccountRepository.save(account);

		log.debug("FCY 계좌 입금 완료: accountNumber={}, currency={}, amount={}",
			accountNumber, currencyCode, amount);
		return account.getAccountNumber();
	}

	public String processAccountCompensateDeposit(String accountNumber, CurrencyCode currencyCode, BigDecimal amount) {
		log.debug("계좌 입금 보상 처리: accountNumber={}, currency={}, amount={}",
			accountNumber, currencyCode, amount);

		return switch (currencyCode) {
			case KRW -> compensateKrwAccountDeposit(accountNumber, amount);
			case USD, EUR, JPY, CNY, VND, INR -> compensateFcyAccountDeposit(accountNumber, currencyCode, amount);
			default -> throw new IllegalArgumentException(
				ErrorMessages.CURRENCY_NOT_SUPPORTED);
		};
	}

	/**
	 * KRW 계좌 입금 보상 처리
	 */
	@Transactional(transactionManager = "krwTransactionManager")
	private String compensateKrwAccountDeposit(String accountNumber, BigDecimal amount) {
		KrwAccount account = krwAccountRepository.findByAccountNumber(accountNumber)
			.orElseThrow(() -> {
				log.warn("KRW 계좌를 찾을 수 없음: accountNumber={}", accountNumber);
				return new IllegalArgumentException(ErrorMessages.ACCOUNT_NOT_FOUND);
			});

		// 잔액 업데이트
		account.debit(amount);
		krwAccountRepository.save(account);

		log.debug("KRW 계좌 입금 보상 완료: accountNumber={}, amount={}", accountNumber, amount);
		return account.getAccountNumber();
	}

	/**
	 * FCY 계좌 입금 보상 처리
	 */
	@Transactional(transactionManager = "fcyTransactionManager")
	private String compensateFcyAccountDeposit(String accountNumber, CurrencyCode currencyCode, BigDecimal amount) {
		FcyAccount account = fcyAccountRepository.findByAccountNumberAndCurrencyCode(accountNumber, currencyCode)
			.orElseThrow(() -> {
				log.warn("FCY 계좌를 찾을 수 없음: accountNumber={}, currency={}", accountNumber, currencyCode);
				return new IllegalArgumentException(ErrorMessages.ACCOUNT_NOT_FOUND);
			});

		// 잔액 업데이트
		account.debit(amount);
		fcyAccountRepository.save(account);

		log.debug("FCY 계좌 입금 보상 완료: accountNumber={}, currency={}, amount={}",
			accountNumber, currencyCode, amount);
		return account.getAccountNumber();
	}
}
