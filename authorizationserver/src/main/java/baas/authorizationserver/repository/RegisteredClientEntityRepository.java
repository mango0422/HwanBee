package baas.authorizationserver.repository;

import baas.authorizationserver.entity.RegisteredClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RegisteredClientEntityRepository extends JpaRepository<RegisteredClientEntity, Long> {

    Optional<RegisteredClientEntity> findByClientId(String clientId);

}
