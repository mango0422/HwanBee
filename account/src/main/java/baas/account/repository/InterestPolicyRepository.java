package baas.account.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import baas.account.entity.policy.InterestPolicy;

public interface InterestPolicyRepository extends JpaRepository<InterestPolicy, Long> {

}
