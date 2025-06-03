package baas.exchange.v2.repository;

import baas.exchange.v2.domain.ExchangeStateLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExchangeStateLogRepository extends JpaRepository<ExchangeStateLog, Long> {

}
