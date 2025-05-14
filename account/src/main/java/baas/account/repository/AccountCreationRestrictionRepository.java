package baas.account.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import baas.account.entity.account.AccountCreationRestriction;

public interface AccountCreationRestrictionRepository extends JpaRepository<AccountCreationRestriction, Long> {
	Optional<AccountCreationRestriction> findByUserId(Long userId);
}
