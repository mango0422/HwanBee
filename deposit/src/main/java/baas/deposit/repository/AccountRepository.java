package baas.deposit.repository;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AccountRepository {

	private final NamedParameterJdbcTemplate jdbcTemplate;

	public BigDecimal findBalanceByAccountNumber(String accountNumber) {
		String sql = "SELECT balance FROM account WHERE account_number = :accountNumber";

		Map<String, Object> params = Map.of("accountNumber", accountNumber);

		return jdbcTemplate.queryForObject(sql, params, BigDecimal.class);
	}

	public int increaseBalance(String accountNumber, BigDecimal amount) {
		String sql = """
            UPDATE account
            SET balance = balance + :amount
            WHERE account_number = :accountNumber
        """;

		Map<String, Object> params = Map.of(
			"accountNumber", accountNumber,
			"amount", amount
		);

		return jdbcTemplate.update(sql, params);
	}
}
