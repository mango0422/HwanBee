package baas.account.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "1원 송금 인증 요청 정보")
public record VerificationConfirmReqDto(

	@Schema(
		description = "인증할 계좌번호",
		example = "1002-123-456789",
		requiredMode = Schema.RequiredMode.REQUIRED
	)
	@NotBlank(message = "계좌번호는 필수입니다.")
	@Pattern(regexp = "^[0-9-]+$", message = "계좌번호 형식이 올바르지 않습니다.")
	String accountNumber,

	@Schema(
		description = "통화 코드",
		example = "KRW",
		allowableValues = {"KRW", "USD", "EUR", "JPY", "CNY"},
		requiredMode = Schema.RequiredMode.REQUIRED
	)
	@NotBlank(message = "통화코드는 필수입니다.")
	@Pattern(regexp = "^(KRW|USD|EUR|JPY|CNY)$", message = "지원하지 않는 통화코드입니다.")
	String currencyCode
) {}
