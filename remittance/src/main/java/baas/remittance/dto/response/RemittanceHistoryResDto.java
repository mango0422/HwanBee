package baas.remittance.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import baas.remittance.entity.Currency;
import baas.remittance.entity.RemittanceTransaction;

public record RemittanceHistoryResDto(
	LocalDateTime createdAt,
	Currency currency,
	String description,
	BigDecimal amount,
	String type  // "입금" 또는 "출금"
) {
	public static RemittanceHistoryResDto fromEntity(RemittanceTransaction tx, String accountNumber) {
		String type = accountNumber.equals(tx.getFromAccountNumber()) ? "출금" : "입금";
		return new RemittanceHistoryResDto(
			tx.getCreatedAt(),
			tx.getCurrency(),
			tx.getDescription(),
			tx.getAmount(),
			type
		);
	}
}

