package baas.account.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record VerificationConfirmReqDto (
	@NotBlank(message = "거래ID는 필수입니다.")
	String transactionId,

	@NotBlank(message = "인증코드는 필수입니다.")
	@Pattern(regexp = "^[0-9]{3}$", message = "인증코드는 3자리 숫자여야 합니다.")
	String inputCode
) {}
