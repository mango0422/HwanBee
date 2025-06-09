package baas.account.service.account;

import static baas.accountdomain.entity.common.CurrencyCode.*;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.account.dto.request.AccountCreationReqDto;
import baas.accountdomain.entity.common.AccountStatus;
import baas.accountdomain.entity.fcy.FcyAccount;
import baas.accountdomain.entity.krw.KrwAccount;
import baas.accountdomain.entity.product.Product;
import baas.accountdomain.global.exception.account.AccountNotFoundException;
import baas.accountdomain.global.exception.product.ProductNotSupportedException;
import baas.accountdomain.repository.fcy.FcyAccountRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class FcyAccountService {

	private final AccountService accountService;
	private final AccountNumberService accountNumberService;
	private final AccountPasswordService accountPasswordService;
	private final FcyAccountRepository fcyAccountRepository;

	/**
	 * 계좌 소유자 검증
	 * 계좌번호와 사용자 ID를 비교하여 소유자 검증
	 * @param userId 사용자 ID
	 * @param accountNumber 계좌번호
	 * @return true: 계좌 소유자, false: 계좌 소유자가 아님
	 */
	public boolean isAccountOwner(Long userId, String accountNumber) {
		FcyAccount account = getByAccountNumber(accountNumber);
		return account.getUserId().equals(userId);
	}

	/**
	 * 계좌 생성 및 저장
	 * @param request 계좌 생성 요청 DTO
	 * @param product 계좌 상품 정보
	 * @return 생성된 계좌 엔티티
	 */
	@Transactional(transactionManager = "fcyTransactionManager")
	public FcyAccount createAccount(Long userId, AccountCreationReqDto request, Product product) {
		// 1. 계좌번호 생성
		String accountNumber = accountNumberService.generateUniqueAccountNumber(product.getProductType());

		// 2. 비밀번호 암호화
		String encodedPassword = accountPasswordService.encodePassword(request.password());

		// 3. 상품 검증
		if(!product.isMultiCurrencySavingsAccount()){
			throw new ProductNotSupportedException();
		}

		FcyAccount fcyAccount = FcyAccount.builder()
			.accountNumber(accountNumber)
			.password(encodedPassword)
			.userId(userId)
			.accountName(request.accountName())
			.status(AccountStatus.OPEN)
			.dailyTransferLimit(request.dailyTransferLimit())
			.interestRate(accountService.determineInterestRate(request))
			.productCode(product.getProductCode())
			.balanceLimit(accountService.determineBalanceLimit(request))
			.currencyCode(fromCode(request.currencyCode()))
			.openDate(request.openDate())
			.withdrawalFeeRate(product.getFeeRateForCurrency(fromCode(request.currencyCode())))
			.build();


		log.info("외화 계좌 생성 완료: accountNumber={}, 통화={}, 상품={}",
			fcyAccount.getAccountNumber(), request.currencyCode(), product.getProductCode());

		fcyAccountRepository.save(fcyAccount);

		return fcyAccount;
	}


	@Transactional(readOnly = true, transactionManager = "fcyTransactionManager")
	public FcyAccount getByAccountNumber(String accountNumber) {
		return fcyAccountRepository.findByAccountNumber(accountNumber)
			.orElseThrow(AccountNotFoundException::new);
	}

	@Transactional(readOnly = true, transactionManager = "fcyTransactionManager")
	public FcyAccount getByAccountNumberAndCurrencyCode(String accountNumber, String currencyCode) {
		return fcyAccountRepository.findByAccountNumberAndCurrencyCode(accountNumber, fromCode(currencyCode))
			.orElseThrow(AccountNotFoundException::new);
	}

	/**
	 * 사용자 ID로 외화 계좌 목록 조회
	 * @param userId 사용자 ID
	 * @return 외화 계좌 목록
	 */
	public List<FcyAccount> getByUserId(Long userId) {
		List<FcyAccount> fcyAccounts = fcyAccountRepository.findByUserId(userId);
		if (fcyAccounts.isEmpty()) {
			log.warn("사용자 ID {}에 해당하는 외화 계좌가 없습니다.", userId);
			throw new AccountNotFoundException();
		}
		return fcyAccounts;
	}
}
