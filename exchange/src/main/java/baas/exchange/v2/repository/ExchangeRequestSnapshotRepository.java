package baas.exchange.v2.repository;

import baas.exchange.v2.domain.ExchangeRequestSnapshot;
import baas.exchange.v2.domain.ExchangeType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExchangeRequestSnapshotRepository extends JpaRepository<ExchangeRequestSnapshot, Long> {

    List<ExchangeRequestSnapshot> findByStatus(ExchangeType status);
}
