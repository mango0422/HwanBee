package baas.account.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(
	description = "1원 인증 확인 요청 DTO",
	example = """
        {
          "transactionId": "KRW-20240521143025-A1B2C3D4",
          "inputCode": "123"
        }
        """
)
public record VerificationConfirmReqDto(

	@Schema(
		description = "인증 거래 ID",
		example = "KRW-20240521143025-A1B2C3D4",
		required = true,
		maxLength = 50,
		pattern = "^[A-Z]{3}-[0-9]{14}-[A-Z0-9]{8}$"
	)
	@NotBlank(message = "거래ID는 필수입니다.")
	String transactionId,

	@Schema(
		description = "사용자가 입력한 3자리 인증코드",
		example = "123",
		required = true,
		minLength = 3,
		maxLength = 3,
		pattern = "^[0-9]{3}$"
	)
	@NotBlank(message = "인증코드는 필수입니다.")
	@Pattern(regexp = "^[0-9]{3}$", message = "인증코드는 3자리 숫자여야 합니다.")
	String inputCode

) {}
