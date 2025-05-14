package baas.account.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import baas.account.entity.account.Account;
import baas.account.entity.account.AccountStatus;

public interface AccountRepository extends JpaRepository<Account, Long> {

	/**
	 * 계좌 ID로 계좌 조회
	 */
	Optional<Account> findByAccountId(Long accountId);

	/**
	 * 계좌 소유자 ID로 계좌 조회
	 */
	List<Account> findByUserId(Long userId);

	/**
	 * 계좌 상태로 계좌 조회
	 */
	List<Account> findByStatus(AccountStatus status);

	/**
	 * 계좌 잔액으로 계좌 조회
	 */
	List<Account> findByBalanceBetween(BigDecimal minBalance, BigDecimal maxBalance);


	/**
	 * 계좌 번호 존재하는지 확인
	 */
	Boolean existsByAccountNumber(String accountNumber);

	/**
	 * 계좌 번호로 계좌 조회
	 */
	Optional<Account> findByAccountNumber(String accountNumber);

}
