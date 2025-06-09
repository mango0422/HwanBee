package baas.accountdomain.repository.fcy;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.entity.fcy.FcyAccount;

public interface FcyAccountRepository extends JpaRepository<FcyAccount, Long> {

	boolean existsByAccountNumber(String accountNumber);

	Optional<FcyAccount> findByAccountNumber(String accountNumber);


	boolean existsByAccountNumberAndCurrencyCode(String accountNumber, String currencyCode);

	boolean existsByUserIdAndAccountNumberAndCurrencyCode(Long userId, String accountNumber, String currencyCode);

	List<String> findAccountNumbersByUserIdAndCurrencyCode(Long userId, String currencyCode);

	Optional<FcyAccount> findByAccountNumberAndCurrencyCode(String accountNumber, CurrencyCode currencyCode);

	List<FcyAccount> findAllByUserId(Long userId);
}
