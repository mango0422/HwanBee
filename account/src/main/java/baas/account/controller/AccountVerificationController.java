package baas.account.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import baas.account.dto.request.VerificationConfirmReqDto;
import baas.account.dto.request.VerificationReqDto;
import baas.account.dto.response.VerificationConfirmResDto;
import baas.account.dto.response.VerificationResDto;
import baas.account.service.verification.AccountVerificationTestService;
import baas.common.response.SuccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("api/accounts/v1/verification")
@RequiredArgsConstructor
@Tag(name = "Account Verification", description = "계좌 인증 관련 API")
public class AccountVerificationController {

	private final AccountVerificationTestService verificationService;

	/**
	 * 1원 송금 요청
	 */
	@Operation(
		summary = "1원 송금 인증 요청",
		description = "계좌 번호로 1원을 송금하여 계좌 소유자 인증을 시작합니다."
	)
	@ApiResponses(value = {
		@ApiResponse(
			responseCode = "200",
			description = "1원 송금 요청 성공",
			content = @Content(
				mediaType = "application/json",
				schema = @Schema(implementation = SuccessResponse.class)
			)
		),
		@ApiResponse(
			responseCode = "400",
			description = "잘못된 요청 데이터",
			content = @Content(mediaType = "application/json")
		),
		@ApiResponse(
			responseCode = "500",
			description = "서버 내부 오류",
			content = @Content(mediaType = "application/json")
		)
	})
	@PostMapping
	public ResponseEntity<SuccessResponse<VerificationResDto>> requestVerification(
		@Parameter(description = "1원 송금 인증 요청 정보", required = true)
		@Valid @RequestBody VerificationReqDto request) {

		log.info("1원 인증 요청: accountNumber={}, currencyCode={}",
			request.accountNumber(), request.currencyCode());

		VerificationResDto verificationResDto = verificationService.requestVerification(request);
		SuccessResponse<VerificationResDto> response = SuccessResponse.onSuccess(HttpStatus.OK.value(), verificationResDto);
		return ResponseEntity.ok(response);
	}

	/**
	 * 인증코드 확인
	 */
	@Operation(
		summary = "인증코드 확인",
		description = "1원 송금 시 전달된 인증코드를 확인하여 계좌 인증을 완료합니다."
	)
	@ApiResponses(value = {
		@ApiResponse(
			responseCode = "200",
			description = "인증코드 확인 성공",
			content = @Content(
				mediaType = "application/json",
				schema = @Schema(implementation = SuccessResponse.class)
			)
		),
		@ApiResponse(
			responseCode = "400",
			description = "잘못된 인증코드 또는 요청 데이터",
			content = @Content(mediaType = "application/json")
		),
		@ApiResponse(
			responseCode = "404",
			description = "해당 거래를 찾을 수 없음",
			content = @Content(mediaType = "application/json")
		),
		@ApiResponse(
			responseCode = "500",
			description = "서버 내부 오류",
			content = @Content(mediaType = "application/json")
		)
	})
	@PostMapping("/confirm")
	public ResponseEntity<SuccessResponse<VerificationConfirmResDto>> confirmVerification(
		@Parameter(description = "인증코드 확인 요청 정보", required = true)
		@Valid @RequestBody VerificationConfirmReqDto request) {

		log.info("인증코드 확인 요청: transactionId={}", request.transactionId());

		VerificationConfirmResDto verificationConfirmResDto = verificationService.confirmVerification(request);
		SuccessResponse<VerificationConfirmResDto> response = SuccessResponse.onSuccess(HttpStatus.OK.value(), verificationConfirmResDto);
		return ResponseEntity.ok(response);
	}
}
