package baas.account.service.verification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.account.config.VerificationTransferProperties;
import baas.account.grpc.client.VerificationTransferGrpcClient;
import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.entity.common.VerificationStatus;
import baas.accountdomain.entity.common.VerificationTransaction;
import baas.accountdomain.entity.product.ProductType;
import baas.accountdomain.global.exception.verification.DailyAttemptLimitExceededException;
import baas.accountdomain.global.exception.verification.DuplicateVerificationInProgressException;
import baas.accountdomain.global.exception.verification.MissingAmountException;
import baas.accountdomain.global.exception.verification.VerificationException;
import baas.accountdomain.repository.common.VerificationTransactionRepository;
import baas.accountdomain.repository.krw.KrwAccountRepository;
import baas.grpc.account.verification.TransferRequest;
import baas.grpc.account.verification.TransferResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class KrwAccountVerificationServiceImpl implements AccountVerificationService {

	private final KrwAccountRepository krwAccountRepository;
	private final VerificationTransactionRepository verificationTransactionRepository;
	private final VerificationTransferGrpcClient grpcClient;
	private final VerificationTransferProperties verificationTransferProperties;

	@Override
	@Transactional(transactionManager = "krwTransactionManager", readOnly = true)
	public boolean validateAccountExists(String accountNumber, String currencyCode) {
		if (!CurrencyCode.KRW.getCode().equals(currencyCode)) {
			return false;
		}

		log.info("국내 계좌 검증: accountNumber={}", accountNumber);
		return krwAccountRepository.existsByAccountNumber(accountNumber);
	}

	@Override
	@Transactional(transactionManager = "krwTransactionManager")
	public String sendVerificationAmount(String accountNumber, String currencyCode, String verificationCode) {
		log.info("국내 계좌 1원 송금 시작: accountNumber={}, currencyCode={}", accountNumber, currencyCode);

		try {
			// 1. 기존 진행중인 인증 확인
			validateNoPendingVerification(accountNumber, CurrencyCode.KRW);

			// 2. 일일 시도 제한 확인
			validateDailyAttemptLimit(accountNumber, CurrencyCode.KRW);

			// 3. 인증 거래 엔티티 생성 및 저장
			VerificationTransaction transaction = createVerificationTransaction(
				accountNumber, CurrencyCode.KRW, verificationCode);
			verificationTransactionRepository.save(transaction);

			// 4. gRPC를 통한 송금 요청 (Proto 메시지 사용)
			TransferResponse response = executeTransferRequest(transaction);

			// 5. 송금 결과에 따른 트랜잭션 업데이트
			if (isTransferSuccessful(response)) {
				updateTransactionWithSuccess(transaction, response);
				log.info("국내 계좌 1원 송금 성공: transactionId={}, reference={}",
					transaction.getTransactionId(), response.getReference());
				return transaction.getTransactionId();
			} else {
				updateTransactionWithFailure(transaction, response);
				throw new VerificationException();
			}

		} catch (VerificationException e) {
			throw e;
		} catch (Exception e) {
			log.error("국내 계좌 1원 송금 중 예상치 못한 오류 발생: accountNumber={}", accountNumber, e);
			throw new VerificationException();
		}
	}

	@Override
	public ProductType getSupportedAccountType() {
		return ProductType.KRW_SAVINGS;
	}

	// === Private 헬퍼 메서드들 ===

	/**
	 * gRPC 송금 요청 실행 (Proto 메시지 사용)
	 */
	private TransferResponse executeTransferRequest(VerificationTransaction transaction) {
		String requestDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

		TransferRequest request = TransferRequest.newBuilder()
			.setTransactionId(transaction.getTransactionId())
			.setFromAccount(verificationTransferProperties.getFromAccount(transaction.getCurrencyCode()))
			.setToAccount(transaction.getAccountNumber())
			.setCurrency(transaction.getCurrencyCode().getCode())
			.setAmount(convertAmountToInt64(verificationTransferProperties.getMinimumAmount(transaction.getCurrencyCode().getCode())))
			.setRequestDatetime(requestDateTime)
			.setMemo(transaction.getTransferMemo())
			.build();

		return grpcClient.sendTransfer(request);
	}

	public Long convertAmountToInt64(BigDecimal amount) {
		if (amount == null) {
			throw new MissingAmountException();
		}
		return amount.multiply(BigDecimal.valueOf(100)).longValue();
	}

	/**
	 * 진행중인 인증이 있는지 확인
	 */
	private void validateNoPendingVerification(String accountNumber, CurrencyCode currencyCode) {
		verificationTransactionRepository
			.findByAccountNumberAndCurrencyCodeAndStatus(accountNumber, currencyCode, VerificationStatus.PENDING)
			.ifPresent(existing -> {
				if (!existing.isExpired()) {
					throw new DuplicateVerificationInProgressException();
				}
			});
	}

	/**
	 * 일일 시도 제한 확인
	 */
	private void validateDailyAttemptLimit(String accountNumber, CurrencyCode currencyCode) {
		LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
		long todayFailedAttempts = verificationTransactionRepository
			.countByAccountNumberAndCurrencyCodeAndStatusAndCreatedAtAfter(
				accountNumber, currencyCode, VerificationStatus.FAILED, todayStart);

		int maxDailyAttempts = verificationTransferProperties.getMaxDailyAttempts();
		if (todayFailedAttempts >= maxDailyAttempts) {
			throw new DailyAttemptLimitExceededException();
		}
	}

	/**
	 * 인증 거래 엔티티 생성
	 */
	private VerificationTransaction createVerificationTransaction(String accountNumber,
		CurrencyCode currencyCode,
		String verificationCode) {
		String transactionId = generateTransactionId();
		String transferMemo =  verificationTransferProperties.createMemo(verificationCode);

		return VerificationTransaction.builder()
			.transactionId(transactionId)
			.accountNumber(accountNumber)
			.currencyCode(currencyCode)
			.verificationCode(verificationCode)
			.status(VerificationStatus.PENDING)
			.attemptCount(0)
			.maxAttempts(3)
			.transferMemo(transferMemo)
			.expiredAt(LocalDateTime.now().plusMinutes(60))
			.requestAt(LocalDateTime.now())
			.build();
	}

	/**
	 * 송금 성공 시 트랜잭션 업데이트
	 */
	private void updateTransactionWithSuccess(VerificationTransaction transaction, TransferResponse response) {
		transaction.updateTransferInfo(
			response.getReference(),
			transaction.getTransferMemo(),
			LocalDateTime.now()
		);
		verificationTransactionRepository.save(transaction);
	}

	/**
	 * 송금 실패 시 트랜잭션 업데이트
	 */
	private void updateTransactionWithFailure(VerificationTransaction transaction, TransferResponse response) {
		transaction.markAsFailed("TRANSFER_FAILED", response.getError());
		verificationTransactionRepository.save(transaction);
	}

	/**
	 * 거래 ID 생성
	 */
	private String generateTransactionId() {
		String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
		String random = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
		return CurrencyCode.KRW.getCode() + "-" + dateTime + "-" + random;
	}

	/**
	 * 송금 성공 여부 확인
	 */
	private boolean isTransferSuccessful(TransferResponse response) {
		return response != null && response.getSuccess();
	}
}
