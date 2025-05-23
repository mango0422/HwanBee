package baas.account.service.facade;

import org.springframework.stereotype.Service;

import baas.account.dto.request.AccountAuthReqDto;
import baas.account.dto.request.AccountDetailReqDto;
import baas.account.dto.response.AccountDetailResDto;
import baas.account.service.account.FcyAccountService;
import baas.account.service.account.KrwAccountService;
import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.entity.fcy.FcyAccount;
import baas.accountdomain.entity.krw.KrwAccount;
import baas.accountdomain.global.exception.account.InvalidPasswordException;
import baas.account.service.account.AccountPasswordService;
import baas.account.service.account.AccountService;
import baas.account.service.account.AccountValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountQueryFacade {

	private final AccountValidationService validationService;
	private final AccountService accountService;
	private final AccountPasswordService accountPasswordService;
	private final FcyAccountService fcyAccountService;
	private final KrwAccountService krwAccountService;


	/**
	 * 계좌 조회 프로세스 전체 조율
	 * @param request 계좌 조회 요청 DTO
	 * @return 계좌 조회 응답 DTO
	 */

	public AccountDetailResDto getAccount(Long userId, AccountDetailReqDto request) {
		// 1. 계좌번호 소유주인지 검증
		validationService.validateAccountNumber(userId, request.accountNumber(), request.currencyCode());

		// 2. 계좌 조회
		if(request.currencyCode().equals(CurrencyCode.KRW)) {
			return AccountDetailResDto.from(krwAccountService.getByAccountNumber(request.accountNumber()));
		} else if (!request.currencyCode().equals(CurrencyCode.KRW)) {
			return AccountDetailResDto.from(fcyAccountService.getByAccountNumber(request.accountNumber()));
		} else {
			throw new IllegalArgumentException("지원하지 않는 통화 코드입니다.");
		}
	}


	/**
	 * 계좌 비밀번호 인증
	 * @param request 계좌 인증 요청 DTO
	 */

	public void authenticateAccount(Long userId, AccountAuthReqDto request) {
		// 1. 계좌번호 소유주인지 검증
		validationService.validateAccountNumber(userId, request.accountNumber(), request.currencyCode());

		// 2. 계좌 조회
		if(request.currencyCode().equals(CurrencyCode.KRW)) {
			KrwAccount account = krwAccountService.getByAccountNumber(request.accountNumber());
			validatePassword(request.password(), account.getPassword());
		} else if (!request.currencyCode().equals(CurrencyCode.KRW)) {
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
