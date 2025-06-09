package baas.account.service.account;

import static baas.accountdomain.entity.common.CurrencyCode.*;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.account.dto.request.AccountCreationReqDto;
import baas.accountdomain.entity.common.AccountStatus;
import baas.accountdomain.entity.krw.KrwAccount;
import baas.accountdomain.entity.product.Product;
import baas.accountdomain.global.exception.account.AccountNotFoundException;
import baas.accountdomain.global.exception.product.ProductNotSupportedException;
import baas.accountdomain.repository.krw.KrwAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class KrwAccountService {
	private final KrwAccountRepository krwAccountRepository;
	private final AccountNumberService accountNumberService;
	private final AccountPasswordService accountPasswordService;
	private final AccountService accountService;


	/**
	 * 계좌 생성 및 저장
	 * @param request 계좌 생성 요청 DTO
	 * @param product 계좌 상품 정보
	 * @return 생성된 계좌 엔티티
	 */
	@Transactional(transactionManager = "krwTransactionManager")
	public KrwAccount createAccount(Long userId, AccountCreationReqDto request, Product product) {
		// 1. 계좌번호 생성
		String accountNumber = accountNumberService.generateUniqueAccountNumber(product.getProductType());

		// 2. 비밀번호 암호화
		String encodedPassword = accountPasswordService.encodePassword(request.password());

		// 3. 상품 검증
		if(!product.isKRWSavingsAccount()){
			throw new ProductNotSupportedException();
		}

		KrwAccount krwAccount = KrwAccount.builder()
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


		log.info("국내 계좌 생성 완료: accountNumber={}, 통화={}, 상품={}",
			krwAccount.getAccountNumber(), request.currencyCode(), product.getProductCode());

		krwAccountRepository.save(krwAccount);

		return krwAccount;
	}

	/**
	 * 계좌 소유자 검증
	 * 계좌번호와 사용자 ID를 비교하여 소유자 검증
	 * @param userId 사용자 ID
	 * @param accountNumber 계좌번호
	 * @return true: 계좌 소유자, false: 계좌 소유자가 아님
	 */
	public boolean isAccountOwner(Long userId, String accountNumber) {
		KrwAccount account = getByAccountNumber(accountNumber);
		return account.getUserId().equals(userId);
	}

	@Transactional(readOnly = true, transactionManager = "krwTransactionManager")
	public KrwAccount getByAccountNumber(String accountNumber) {
		return krwAccountRepository.findByAccountNumber(accountNumber)
			.orElseThrow(AccountNotFoundException::new);
	}

	/*
	* 한국 계좌 목록 조회
	* @param userId 사용자 ID
	* @param accountNumber 계좌번호
	* @return 계좌 인증 여부
	*
	 */
	@Transactional(readOnly = true, transactionManager = "krwTransactionManager")
	public List<KrwAccount> getByUserId(Long userId) {
		return krwAccountRepository.findAllByUserId(userId);
	}
}
