package baas.remittance.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record RemittanceHistoryReqDto(
	@Schema(description = "계좌번호", example = "15002-123-456789", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "계좌번호는 필수입니다")
	String accountNumber,

	@Schema(description = "통화코드", example = "KRW", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "통화코드는 필수입니다")
	String currencyCode
) {
}
