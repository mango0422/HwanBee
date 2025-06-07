package baas.deposit.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import baas.deposit.entity.Deposit;

public interface DepositRepository extends JpaRepository<Deposit, Long> {


	Optional<Deposit> findByDepositId(String depositId);

	Optional<Deposit> findByParentTransactionId(String parentTransactionId);

	boolean existsByParentTransactionId(String transactionId);
}
