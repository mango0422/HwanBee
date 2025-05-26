package baas.account.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 계좌 인증 요청 DTO
 */
public record AccountAuthReqDto(

	@Schema(description = "계좌번호", example = "15002-123-456789", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank(message = "계좌번호는 필수입니다") String accountNumber,

	@Schema(description = "4자리 숫자 비밀번호", example = "1234", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank(message = "비밀번호는 필수입니다") @Pattern(regexp = "^\\d{4}$") String password,
	@Schema(description = "통화코드", example = "KRW", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank(message = "통화코드는 필수입니다") String currencyCode)
{
}
