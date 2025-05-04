package baas.account.service.facade;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.account.dto.request.AccountAuthReqDto;
import baas.account.dto.request.AccountDetailReqDto;
import baas.account.dto.response.AccountDetailResDto;
import baas.account.entity.account.Account;
import baas.account.global.exception.account.InvalidPasswordException;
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
	/**
	 * 계좌 조회 프로세스 전체 조율
	 * @param request 계좌 조회 요청 DTO
	 * @return 계좌 조회 응답 DTO
	 */
	@Transactional
	public AccountDetailResDto getAccount(Long userId, AccountDetailReqDto request) {
		// 1. 요청자의 계좌번호 유효성 검증
		validationService.validateAccountNumber(userId, request.accountNumber());

		// 2. 계좌 조회
		Account account = accountService.getByAccountNumber(request.accountNumber());

		// 3. 응답 생성
		return AccountDetailResDto.from(account);
	}

	/**
	 * 계좌 비밀번호 인증
	 * @param request 계좌 인증 요청 DTO
	 */
	@Transactional
	public void authenticateAccount(Long userId, AccountAuthReqDto request) {
		// 1. 계좌번호 소유주인지 검증
		validationService.validateAccountNumber(userId, request.accountNumber());

		// 2. 계좌 비밀번호 검증
		Account account = accountService.getByAccountNumber(request.accountNumber());
		if (!accountPasswordService.verifyPassword(request.password(), account.getPassword())) {
			throw new InvalidPasswordException();
		}
	}
}
