package baas.accountdomain.repository.fcy;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import baas.accountdomain.entity.fcy.FcyAccount;

public interface FcyAccountRepository extends JpaRepository<FcyAccount, Long> {

	boolean existsByAccountNumber(String accountNumber);

	Optional<FcyAccount> findByAccountNumber(String accountNumber);
}
