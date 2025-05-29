package baas.exchange.v2.repository;

import baas.exchange.v2.domain.ForeignDeposit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ForeignDepositRepository extends JpaRepository<ForeignDeposit, Long> {
}
