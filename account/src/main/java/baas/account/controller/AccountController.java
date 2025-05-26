package baas.account.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import baas.account.dto.request.AccountAuthReqDto;
import baas.account.dto.request.AccountCreationReqDto;
import baas.account.dto.request.AccountDetailReqDto;
import baas.account.dto.response.AccountCreationResDto;
import baas.account.dto.response.AccountDetailResDto;
import baas.account.service.facade.AccountCreationFacade;
import baas.account.service.facade.AccountQueryFacade;
import baas.common.response.SuccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("api/accounts/v1")
@RequiredArgsConstructor
public class AccountController {

	private final AccountCreationFacade accountCreationFacade;
	private final AccountQueryFacade accountQueryFacade;

	@PostMapping
	@Operation(summary = "계좌 생성", description = "사용자의 국내 또는 외화 계좌를 생성합니다.")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "계좌 생성 성공"),
		@ApiResponse(responseCode = "400", description = "잘못된 요청"),
		@ApiResponse(responseCode = "500", description = "서버 오류")
	})
	public ResponseEntity<SuccessResponse<AccountCreationResDto>> createAccount(
		@RequestHeader("X-USER-ID") Long userId,
		@RequestBody AccountCreationReqDto request) {

		AccountCreationResDto accountResDto = accountCreationFacade.createAccount(userId, request);
		SuccessResponse<AccountCreationResDto> response = SuccessResponse.onSuccess(HttpStatus.CREATED.value(), accountResDto);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}


	@PostMapping("/details")
	@Operation(summary = "계좌 조회", description = "계좌 번호를 입력받아 해당 계좌의 정보를 반환합니다.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "계좌 조회 성공"),
		@ApiResponse(responseCode = "400", description = "잘못된 요청"),
		@ApiResponse(responseCode = "500", description = "서버 오류")
	})
	public ResponseEntity<SuccessResponse<AccountDetailResDto>> getAccount(
		@RequestHeader("X-USER-ID") Long userId,
		@RequestBody AccountDetailReqDto request) {

		AccountDetailResDto accountResDto = accountQueryFacade.getAccount(userId, request);
		SuccessResponse<AccountDetailResDto> response = SuccessResponse.onSuccess(HttpStatus.OK.value(), accountResDto);

		return ResponseEntity.ok(response);
	}

	@PostMapping("/auth")
	@Operation(summary = "계좌 비밀번호 인증", description = "계좌 비밀번호를 입력받아 해당 계좌의 비밀번호 인증을 수행합니다.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "계좌 비밀번호 인증 성공"),
		@ApiResponse(responseCode = "400", description = "잘못된 요청"),
		@ApiResponse(responseCode = "500", description = "서버 오류")
	})
	public ResponseEntity<SuccessResponse<Void>> authenticateAccount(
		@RequestHeader("X-USER-ID") Long userId,
		@RequestBody AccountAuthReqDto request) {

		accountQueryFacade.authenticateAccount(userId, request);
		SuccessResponse<Void> response = SuccessResponse.onSuccess(HttpStatus.OK.value());

		return ResponseEntity.ok(response);
	}

}
