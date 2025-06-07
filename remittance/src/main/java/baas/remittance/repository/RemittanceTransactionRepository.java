package baas.remittance.repository;

import java.util.List;
import java.util.Optional;

import baas.remittance.entity.RemittanceTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RemittanceTransactionRepository extends JpaRepository<RemittanceTransaction, String> {
	/**
	 * 송금 트랜잭션을 거래 ID로 조회합니다.
	 *
	 * @param clientTransactionId 거래 ID
	 * @return 송금 트랜잭션
	 */
	Optional<RemittanceTransaction> findByClientTransactionId(String clientTransactionId);

	@Query("""
        SELECT r FROM RemittanceTransaction r
        WHERE r.status = 'SUCCESS'
        AND (r.fromAccountNumber = :accountNumber OR r.toAccountNumber = :accountNumber)
        ORDER BY r.createdAt DESC
    """)
	List<RemittanceTransaction> findSuccessfulTransactionsByAccount(@Param("accountNumber") String accountNumber);
}
