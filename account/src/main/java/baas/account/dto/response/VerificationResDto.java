package baas.account.dto.response;

import baas.accountdomain.entity.common.VerificationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "1원 인증 요청 응답 DTO")
public record VerificationResDto(
	@Schema(description = "거래 ID", example = "veri202405210001", required = true)
	String transactionId,

	@Schema(description = "인증 상태", example = "PENDING", allowableValues = {"PENDING", "VERIFIED", "FAILED", "EXPIRED"}, required = true)
	String status,

	@Schema(description = "응답 메시지", example = "1원 송금이 요청되었습니다. 수취내역의 인증번호를 확인해주세요.", required = true)
	String message
) {

	/**
	 * 성공 응답 생성
	 */
	public static VerificationResDto success(String transactionId) {
		return new VerificationResDto(
			transactionId,
			VerificationStatus.PENDING.name(),
			"0원 송금이 요청되었습니다. 수취내역의 인증번호를 확인해주세요."
		);
	}

	/**
	 * 실패 응답 생성
	 */
	public static VerificationResDto failure(String message) {
		return new VerificationResDto(
			null,
			VerificationStatus.FAILED.name(),
			message
		);
	}
}
