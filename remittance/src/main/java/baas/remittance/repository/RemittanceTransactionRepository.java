package baas.remittance.repository;

import baas.remittance.entity.RemittanceTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RemittanceTransactionRepository extends JpaRepository<RemittanceTransaction, String> {
}
