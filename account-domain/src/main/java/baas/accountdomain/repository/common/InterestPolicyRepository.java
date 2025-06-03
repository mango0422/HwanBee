package baas.accountdomain.repository.common;

import org.springframework.data.jpa.repository.JpaRepository;

import baas.accountdomain.entity.policy.InterestPolicy;

public interface InterestPolicyRepository extends JpaRepository<InterestPolicy, Long> {

}
