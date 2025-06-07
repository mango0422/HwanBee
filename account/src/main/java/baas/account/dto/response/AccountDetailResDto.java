package baas.account.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

import baas.accountdomain.entity.fcy.FcyAccount;
import baas.accountdomain.entity.krw.KrwAccount;
import baas.accountdomain.entity.product.ProductType;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 계좌 단건 조회 응답 DTO
 */
@Schema(description = "계좌 단건 조회 응답")
public record AccountDetailResDto(
	@Schema(description = "계좌번호", example = "15002-123-456789")
	String accountNumber,

	@Schema(description = "계좌 상태 (OPEN, FROZEN, CLOSED 등)", example = "OPEN")
	String status,

	@Schema(description = "통화코드", example = "KRW")
	String currencyCode,

	@Schema(description = "상품코드", example = "DP001")
	String productCode,

	@Schema(description = "신규일자 (계좌 개설일)", example = "2023-01-15")
	LocalDate openDate,

	@Schema(description = "만기일자", example = "2024-01-15")
	LocalDate maturityDate,

	@Schema(description = "계좌 유형 (KRW_SAVINGS / MULTI_CURRENCY_SAVINGS)", example = "KRW_SAVINGS")
	String accountType,

	@Schema(description = "잔액", example = "1000000.00")
	BigDecimal balance
) {
	/**
	 * FcyAccount 엔티티로부터 DTO 생성
	 */
	public static AccountDetailResDto of(FcyAccount account, ProductType productType) {
		return new AccountDetailResDto(
			account.getAccountNumber(),
			account.getStatus().name(),
			account.getCurrencyCode().name(),
			account.getProductCode(),
			account.getOpenDate(),
			account.getMaturityDate(),
			productType.name(),
			account.getBalance()
		);
	}

	/**
	 * KrwAccount 엔티티로부터 DTO 생성
	 */
	public static AccountDetailResDto of(KrwAccount account, ProductType productType) {
		return new AccountDetailResDto(
			account.getAccountNumber(),
			account.getStatus().name(),
			account.getCurrencyCode().name(),
			account.getProductCode(),
			account.getOpenDate(),
			account.getMaturityDate(),
			productType.name(),
			account.getBalance()
		);
	}
}
