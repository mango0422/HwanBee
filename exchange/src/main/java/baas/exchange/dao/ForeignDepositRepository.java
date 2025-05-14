package baas.exchange.dao;

import baas.exchange.domain.ForeignDeposit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ForeignDepositRepository extends JpaRepository<ForeignDeposit, Long> {
}
