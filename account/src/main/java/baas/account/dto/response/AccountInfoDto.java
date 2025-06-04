package baas.account.dto.response;

import java.time.LocalDate;

import baas.accountdomain.entity.fcy.FcyAccount;
import baas.accountdomain.entity.krw.KrwAccount;
import baas.accountdomain.entity.product.ProductType;

public record AccountInfoDto(
	String accountNumber,
	String accountStatus,
	String currencyCode,
	String productCode,
	LocalDate openDate,
	LocalDate maturityDate,
	String accountType
) {

	/**
	 * KrwAccount 엔티티로부터 생성
	 */
	public static AccountInfoDto fromKrwAccount(KrwAccount account) {
		return new AccountInfoDto(
			account.getAccountNumber(),
			account.getStatus().name(),
			account.getCurrencyCode().getCode(),
			account.getProductCode(),
			account.getOpenDate(),
			account.getMaturityDate(),
			ProductType.KRW_SAVINGS.name()
		);
	}


	/**
	 * FcyAccount 엔티티로부터 생성
	 */
	public static AccountInfoDto fromFcyAccount(FcyAccount account) {
		return new AccountInfoDto(
			account.getAccountNumber(),
			account.getStatus().name(),
			account.getCurrencyCode().getCode(),
			account.getProductCode(),
			account.getOpenDate(),
			account.getMaturityDate(),
			ProductType.MULTI_CURRENCY_SAVINGS.name()
		);
	}
}
