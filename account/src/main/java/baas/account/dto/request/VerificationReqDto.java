package baas.account.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record VerificationReqDto(
	@NotBlank(message = "계좌번호는 필수입니다.")
	@Pattern(regexp = "^[0-9-]+$", message = "계좌번호 형식이 올바르지 않습니다.")
	String accountNumber,

	@NotBlank(message = "통화코드는 필수입니다.")
	@Pattern(regexp = "^(KRW|USD|EUR|JPY|CNY)$", message = "지원하지 않는 통화코드입니다.")
	String currencyCode
) {}
