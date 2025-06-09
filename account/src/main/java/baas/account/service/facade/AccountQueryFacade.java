package baas.account.service.facade;

import static baas.accountdomain.entity.common.CurrencyCode.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import baas.account.dto.request.AccountAuthReqDto;
import baas.account.dto.request.AccountDetailReqDto;
import baas.account.dto.response.AccountDetailResDto;
import baas.account.service.account.AccountValidationService;
import baas.account.service.account.FcyAccountService;
import baas.account.service.account.KrwAccountService;
import baas.account.service.product.ProductService;
import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.entity.fcy.FcyAccount;
import baas.accountdomain.entity.krw.KrwAccount;
import baas.accountdomain.entity.product.Product;
import baas.accountdomain.global.exception.account.InvalidPasswordException;
import baas.account.service.account.AccountPasswordService;
import baas.accountdomain.global.exception.currency.CurrencyNotSupportedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountQueryFacade {

	private final AccountValidationService validationService;
	private final AccountPasswordService accountPasswordService;
	private final FcyAccountService fcyAccountService;
	private final KrwAccountService krwAccountService;
	private final ProductService productService;


	/**
	 * 계좌 조회 프로세스 전체 조율
	 * @param request 계좌 조회 요청 DTO
	 * @return 계좌 조회 응답 DTO
	 */
	public AccountDetailResDto getAccount(Long userId, AccountDetailReqDto request) {
		// 1. 계좌번호 소유주인지 검증
		validationService.validateAccountNumber(userId, request.accountNumber(), request.currencyCode());

		// 2. 통화 코드 파싱
		CurrencyCode currencyCode = fromCode(request.currencyCode());

		// 3. 통화별 계좌 조회 및 응답 생성
		return switch (currencyCode) {
			case KRW -> getKrwAccountDetail(request.accountNumber());
			case USD, EUR, JPY, CNY, VND, INR -> getFcyAccountDetail(request.accountNumber());
			default -> throw new CurrencyNotSupportedException();
		};
	}

	/**
	 * 계좌 목록 조회
	 * @param userId 사용자 ID
	 *
	 */
	public List<AccountDetailResDto> getAccountList(Long userId) {
		// 1. 사용자 ID로 KRW 계좌 목록 조회
		List<KrwAccount> krwAccounts = Optional.ofNullable(krwAccountService.getByUserId(userId))
			.orElse(Collections.emptyList());
		List<AccountDetailResDto> krwAccountDetails = krwAccounts.stream()
			.map(account -> getKrwAccountDetail(account.getAccountNumber()))
			.toList();

		// 2. 사용자 ID로 FCY 계좌 목록 조회
		List<FcyAccount> fcyAccounts = Optional.ofNullable(fcyAccountService.getByUserId(userId))
			.orElse(Collections.emptyList());
		List<AccountDetailResDto> fcyAccountDetails = fcyAccounts.stream()
			.map(account -> getFcyAccountDetail(account.getAccountNumber()))
			.toList();

		// 3. 두 목록 합치기
		List<AccountDetailResDto> allAccounts = new ArrayList<>(krwAccountDetails);
		allAccounts.addAll(fcyAccountDetails);
		return allAccounts;
	}





	/**
	 * KRW 계좌 상세 정보 조회
	 * @param accountNumber 계좌 번호
	 */
	private AccountDetailResDto getKrwAccountDetail(String accountNumber) {
		KrwAccount account = krwAccountService.getByAccountNumber(accountNumber);
		Product product = productService.getProductByCode(account.getProductCode());
		return AccountDetailResDto.of(account, product.getProductType());
	}

	/**
	 * FCY 계좌 상세 정보 조회
	 * @param accountNumber 계좌 번호
	 */
	private AccountDetailResDto getFcyAccountDetail(String accountNumber) {
		FcyAccount account = fcyAccountService.getByAccountNumber(accountNumber);
		Product product = productService.getProductByCode(account.getProductCode());
		return AccountDetailResDto.of(account, product.getProductType());
	}

	/**
	 * 계좌 비밀번호 인증
	 * @param request 계좌 인증 요청 DTO
	 */

	public void authenticateAccount(Long userId, AccountAuthReqDto request) {
		// 1. 계좌번호 소유주인지 검증
		validationService.validateAccountNumber(userId, request.accountNumber(), request.currencyCode());

		// 2. 계좌 조회
		if(fromCode(request.currencyCode()).equals(CurrencyCode.KRW)) {
			KrwAccount account = krwAccountService.getByAccountNumber(request.accountNumber());
			validatePassword(request.password(), account.getPassword());
		} else if (!fromCode(request.currencyCode()).equals(CurrencyCode.KRW)) {
			FcyAccount account = fcyAccountService.getByAccountNumber(request.accountNumber());
			validatePassword(request.password(), account.getPassword());
		} else {
			throw new IllegalArgumentException("지원하지 않는 통화 코드입니다.");
		}

	}
	/**
	 * 비밀번호 검증
	 * @param rawPassword 입력된 비밀번호
	 * @param encodedPassword 저장된 비밀번호
	 */
	private void validatePassword(String rawPassword, String encodedPassword) {
		if (!accountPasswordService.verifyPassword(rawPassword, encodedPassword)) {
			throw new InvalidPasswordException();
		}
	}
}
