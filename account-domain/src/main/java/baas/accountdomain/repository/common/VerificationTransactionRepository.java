package baas.accountdomain.repository.common;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.entity.common.VerificationStatus;

import baas.accountdomain.entity.common.VerificationTransaction;
public interface VerificationTransactionRepository extends JpaRepository<VerificationTransaction, String> {

	// 계좌별 인증 이력 조회
	List<VerificationTransaction> findByAccountNumberAndCurrencyCodeOrderByCreatedAtDesc(
		String accountNumber, CurrencyCode currencyCode);

	// 성공한 인증 조회
	List<VerificationTransaction> findByAccountNumberAndStatusOrderByVerifiedAtDesc(
		String accountNumber, VerificationStatus status);

	// 진행중인 인증 조회
	Optional<VerificationTransaction> findByAccountNumberAndCurrencyCodeAndStatus(
		String accountNumber, CurrencyCode currencyCode, VerificationStatus status);

	// 일일 시도 횟수 카운트
	@Query("SELECT COUNT(v) FROM VerificationTransaction v WHERE v.accountNumber = :accountNumber " +
		"AND v.currencyCode = :currencyCode AND v.status = :status AND v.createdAt >= :fromDate")
	long countByAccountNumberAndCurrencyCodeAndStatusAndCreatedAtAfter(
		@Param("accountNumber") String accountNumber,
		@Param("currencyCode") CurrencyCode currencyCode,
		@Param("status") VerificationStatus status,
		@Param("fromDate") LocalDateTime fromDate);

	// 만료된 인증 자동 업데이트
	@Modifying
	@Query("UPDATE VerificationTransaction v SET v.status = :expiredStatus WHERE v.expiredAt < :now AND v.status = :pendingStatus")
	int updateExpiredTransactions(@Param("expiredStatus") VerificationStatus expiredStatus,
		@Param("now") LocalDateTime now,
		@Param("pendingStatus") VerificationStatus pendingStatus);

	Optional<VerificationTransaction> findByTransactionId(String transactionId);
}
