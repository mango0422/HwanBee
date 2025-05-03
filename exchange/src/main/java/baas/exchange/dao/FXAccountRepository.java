package baas.exchange.dao;

import baas.exchange.domain.FXAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FXAccountRepository extends JpaRepository<FXAccount, Long> {
}
