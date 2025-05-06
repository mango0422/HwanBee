package baas.account.service.account;

import static baas.account.entity.account.CurrencyCode.*;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.account.dto.request.AccountCreationReqDto;
import baas.account.entity.account.Account;
import baas.account.entity.account.AccountStatus;
import baas.account.entity.account.CurrencyCode;
import baas.account.entity.account.FcyAccount;
import baas.account.entity.account.KrwAccount;
import baas.account.entity.product.Product;
import baas.account.global.exception.account.AccountCreationFailedException;
import baas.account.global.exception.account.AccountNotFoundException;
import baas.account.global.exception.product.ProductNotSupportedException;
import baas.account.repository.AccountRepository;
import baas.account.service.product.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountService {

	private final AccountRepository accountRepository;
	private final ProductService productService;
	private final AccountNumberService accountNumberService;
	private final AccountPasswordService accountPasswordService;

	/**
	 * 계좌 생성 및 저장
	 * @param request 계좌 생성 요청 DTO
	 * @param product 계좌 상품 정보
	 * @return 생성된 계좌 엔티티
	 */
	public Account createAccount(Long userId, AccountCreationReqDto request, Product product) {
		// 계좌번호 생성
		String accountNumber = accountNumberService.generateUniqueAccountNumber(product.getProductType());
		String encodedPassword = accountPasswordService.encodePassword(request.password());

		// 공통 빌더 설정을 위한 메서드
		Account account;

		// 계좌 유형에 따른 분기
		if (request.currencyCode().equals(CurrencyCode.KRW.getCode()) && product.isKRWSavingsAccount()) {
			account = KrwAccount.builder()
				.accountNumber(accountNumber)
				.password(encodedPassword)
				.userId(userId)
				.accountName(request.accountName())
				.status(AccountStatus.OPEN)
				.dailyTransferLimit(request.dailyTransferLimit())
				.interestRate(determineInterestRate(request))
				.product(product)
				.balanceLimit(determineBalanceLimit(request))
				.currencyCode(fromCode(request.currencyCode()))
				.openDate(request.openDate())
				.build();
		} else if (!request.currencyCode().equals(CurrencyCode.KRW.getCode()) && product.isMultiCurrencySavingsAccount()) {
			account = FcyAccount.builder()
				.accountNumber(accountNumber)
				.password(encodedPassword)
				.userId(userId)
				.accountName(request.accountName())
				.status(AccountStatus.OPEN)
				.dailyTransferLimit(request.dailyTransferLimit())
				.interestRate(determineInterestRate(request))
				.product(product)
				.balanceLimit(determineBalanceLimit(request))
				.currencyCode(fromCode(request.currencyCode()))
				.openDate(request.openDate())
				.build();
		} else {
			throw new ProductNotSupportedException();
		}

		if (account == null) {
			throw new AccountCreationFailedException();
		}

		log.info("계좌 팩토리에서 계좌 생성 완료: accountNumber={}, 통화={}, 상품={}",
			account.getAccountNumber(), request.currencyCode(), product.getProductCode());

		accountRepository.save(account);

		return account;
	}

	/**
	 * 계좌 생성 시 기본 한도 계산
	 * @param request 계좌 생성 요청 DTO
	 * @return 계산된 기본 한도 금액
	 */
	private BigDecimal determineBalanceLimit(AccountCreationReqDto request) {
		if (request.productCode() != null) {
			return productService.getMaxBalance(request.productCode());
		}
		return BigDecimal.ZERO;
	}

	/**
	 * 계좌 생성 시 기본 한도 계산
	 * @param request 계좌 생성 요청 DTO
	 * @return 계산된 기본 한도 금액
	 */
	private BigDecimal determineInterestRate(AccountCreationReqDto request) {
		if (request.productCode() != null) {
			return productService.getBaseInterestRate(request.productCode());
		}
		return BigDecimal.ZERO;
	}


	/**
	 * 계좌 소유자 검증
	 * 계좌번호와 사용자 ID를 비교하여 소유자 검증
	 * @param userId 사용자 ID
	 * @param accountNumber 계좌번호
	 * @return true: 계좌 소유자, false: 계좌 소유자가 아님
	 */
	public boolean isAccountOwner(Long userId, String accountNumber) {
		Account account = accountRepository.findByAccountNumber(accountNumber)
			.orElseThrow(() -> new AccountNotFoundException());
		return account.getUserId().equals(userId);
	}


	/**
	 * 계좌 단건 조회
	 *
	 * @param accountNumber 계좌번호
	 * @return 계좌 상세 정보
	 * @throws AccountNotFoundException 계좌를 찾을 수 없는 경우
	 */
	@Transactional(readOnly = true)
	public Account getByAccountNumber(String accountNumber) {
		return accountRepository.findByAccountNumber(accountNumber)
			.orElseThrow(() -> new AccountNotFoundException());
	}
}
