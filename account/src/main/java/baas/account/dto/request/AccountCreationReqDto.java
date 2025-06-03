package baas.account.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 계좌 생성 요청 DTO
 */
@Schema(description = "계좌 생성 요청 DTO")
public record AccountCreationReqDto(

	@Schema(description = "계좌 이름", example = "비상금통장", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "계좌 이름은 필수입니다")
	@Size(max = 100)
	String accountName,

	@Schema(description = "통화 코드 (ISO 4217 기준)", example = "KRW", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "통화 코드는 필수입니다")
	@Size(min = 3, max = 3)
	String currencyCode,

	@Schema(description = "4자리 숫자 비밀번호", example = "1234", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "비밀번호는 필수입니다")
	@Pattern(regexp = "^\\d{4}$")
	String password,

	@Schema(description = "상품코드", example = "KRW_SAVINGS_001", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "상품코드는 필수입니다")
	String productCode,

	@Schema(description = "1일 이체 한도", example = "5000000")
	@NotNull(message = "1일 이체 한도는 필수입니다")
	BigDecimal dailyTransferLimit,

	@Schema(description = "계좌 사용 목적", example = "월급 통장", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "계좌 사용 목적은 필수입니다")
	String usagePurpose,

	@Schema(description = "통장 대여 목적 요청 여부", example = "false", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotNull(message = "통장 대여 목적 요청 여부는 필수입니다")
	Boolean thirdPartyRequest,

	@Schema(description = "대출 목적 요청 여부", example = "false", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotNull(message = "대출 목적 요청 여부는 필수입니다")
	Boolean loanPurposeRequest,

	@Schema(description = "동의한 약관 ID 리스트", example = "[1, 2, 3]", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotNull(message = "동의한 약관 ID 리스트는 필수입니다")
	List<Long> agreedTermIds,

	@Schema(description = "계좌 개설일", example = "2023-10-01", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotNull(message = "계좌 개설일은 필수입니다")
	LocalDate openDate
) {

}
