package baas.account.dto.response;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonInclude;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
@Schema(description = "1원 인증 확인 응답 DTO")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record VerificationConfirmResDto(
	@Schema(description = "인증 성공 여부", example = "true", required = true)
	Boolean verified,

	@Schema(description = "계좌번호", example = "15002-123-456789")
	String accountNumber,

	@Schema(description = "계좌 상태", example = "OPEN", allowableValues = {"OPEN", "CLOSED", "SUSPENDED", "DORMANT"})
	String accountStatus,

	@Schema(description = "통화코드", example = "KRW", allowableValues = {"KRW", "USD", "EUR", "JPY", "CNY"})
	String currencyCode,

	@Schema(description = "상품코드", example = "DP001")
	String productCode,

	@Schema(description = "계좌 개설일", example = "2023-01-15", pattern = "yyyy-MM-dd")
	LocalDate openDate,

	@Schema(description = "만기일", example = "2024-01-15", pattern = "yyyy-MM-dd")
	LocalDate maturityDate,

	@Schema(description = "계좌 유형", example = "KRW_SAVINGS", allowableValues = {"KRW_SAVINGS", "KRW_CHECKING", "FCY_SAVINGS", "FCY_CHECKING"})
	String accountType,

	@Schema(description = "응답 메시지", example = "인증이 완료되었습니다.")
	String message
) {

	/**
	 * 인증 성공 응답 생성
	 */
	public static VerificationConfirmResDto success(String accountNumber,
		String accountStatus,
		String currencyCode,
		String productCode,
		LocalDate openDate,
		LocalDate maturityDate,
		String accountType) {
		return new VerificationConfirmResDto(
			true,
			accountNumber,
			accountStatus,
			currencyCode,
			productCode,
			openDate,
			maturityDate,
			accountType,
			"인증이 완료되었습니다."
		);
	}

	/**
	 * 인증 실패 응답 생성
	 */
	public static VerificationConfirmResDto failure(String message) {
		return new VerificationConfirmResDto(
			false,
			null,
			null,
			null,
			null,
			null,
			null,
			null,
			message
		);
	}

}
