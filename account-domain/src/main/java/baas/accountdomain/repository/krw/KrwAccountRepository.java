package baas.accountdomain.repository.krw;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import baas.accountdomain.entity.krw.KrwAccount;

public interface KrwAccountRepository extends JpaRepository<KrwAccount, Long> {

	boolean existsByAccountNumber(String accountNumber);

	Optional<KrwAccount> findByAccountNumber(String accountNumber);

	boolean existsByUserIdAndAccountNumber(Long userId, String accountNumber);

	List<String> findAccountNumbersByUserId(Long userId);

	List<KrwAccount> findAllByUserId(Long userId);
}
