package baas.account.dto.response;


import baas.accountdomain.entity.fcy.FcyAccount;
import baas.accountdomain.entity.krw.KrwAccount;
import baas.accountdomain.entity.product.ProductType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "계좌 생성 응답 DTO")
public record AccountCreationResDto(
	@Schema(description = "생성된 계좌 ID", example = "1000001")
	Long accountId,

	@Schema(description = "계좌 번호", example = "110-123-456789")
	String accountNumber,

	@Schema(description = "계좌 이름", example = "비상금통장")
	String accountName,

	@Schema(description = "계좌 타입", example = "KRW_SAVINGS")
	ProductType productType
) {

	public static AccountCreationResDto of(FcyAccount account, ProductType productType) {
		return new AccountCreationResDto(
			account.getFcyAccountId(),
			account.getAccountNumber(),
			account.getAccountName(),
			productType
		);
	}

	public static AccountCreationResDto of(KrwAccount account, ProductType productType) {
		return new AccountCreationResDto(
			account.getKrwAccountId(),
			account.getAccountNumber(),
			account.getAccountName(),
			productType
		);
	}
}
