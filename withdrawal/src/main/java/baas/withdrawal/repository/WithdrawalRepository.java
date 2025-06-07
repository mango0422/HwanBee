package baas.withdrawal.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import baas.withdrawal.entity.Withdrawal;

public interface WithdrawalRepository extends JpaRepository<Withdrawal, Long> {


	Optional<Withdrawal> findByWithdrawalId(String withdrawalId);

	List<Withdrawal> findByParentTransactionId(String parentTransactionId);

	boolean existsByParentTransactionId(String transactionId);
}
