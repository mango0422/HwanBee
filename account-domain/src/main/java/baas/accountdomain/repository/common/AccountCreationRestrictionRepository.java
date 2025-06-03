package baas.accountdomain.repository.common;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import baas.accountdomain.entity.common.AccountCreationRestriction;

public interface AccountCreationRestrictionRepository extends JpaRepository<AccountCreationRestriction, Long> {
	Optional<AccountCreationRestriction> findByUserId(Long userId);
}
