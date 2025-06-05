package baas.remittance.repository;

import java.util.Optional;

import baas.remittance.entity.RemittanceTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RemittanceTransactionRepository extends JpaRepository<RemittanceTransaction, String> {
	/**
	 * 송금 트랜잭션을 거래 ID로 조회합니다.
	 *
	 * @param clientTransactionId 거래 ID
	 * @return 송금 트랜잭션
	 */
	Optional<RemittanceTransaction> findByClientTransactionId(String clientTransactionId);
}
