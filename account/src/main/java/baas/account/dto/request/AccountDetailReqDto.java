package baas.account.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 계좌 단건 조회 요청 DTO
 */
@Schema(description = "계좌 단건 조회 요청")
public record AccountDetailReqDto(
	@Schema(description = "계좌번호", example = "15002-123-456789", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "계좌번호는 필수입니다")
	String accountNumber,

	@Schema(description = "통화코드", example = "KRW", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "통화코드는 필수입니다")
	String currencyCode

) {
}
