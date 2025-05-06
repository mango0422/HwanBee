package baas.customer.security.jwt.repository;

import baas.customer.security.jwt.domain.RefreshToken;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends CrudRepository<RefreshToken, String> {

    @Override
    Optional<RefreshToken> findById(String refreshToken);

    Optional<RefreshToken> findByUserId(String userId);
}
