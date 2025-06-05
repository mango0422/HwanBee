package baas.account.service.verification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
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
import baas.accountdomain.repository.fcy.FcyAccountRepository;
import baas.grpc.account.verification.TransferRequest;
import baas.grpc.account.verification.TransferResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class FcyAccountVerificationServiceImpl implements AccountVerificationService {

	private final FcyAccountRepository fcyAccountRepository;
	private final VerificationTransactionRepository verificationTransactionRepository;
	private final VerificationTransferGrpcClient grpcClient;
	private final VerificationTransferProperties verificationTransferProperties;

	@Override
	@Transactional(transactionManager = "fcyTransactionManager", readOnly = true)
	public boolean validateAccountExists(String accountNumber, String currencyCode) {
		return fcyAccountRepository.existsByAccountNumberAndCurrencyCode(accountNumber, currencyCode);
	}

	@Override
	@Transactional(transactionManager = "fcyTransactionManager")
	public String sendVerificationAmount(String accountNumber, String currencyCode, String verificationCode) {
		CurrencyCode code = CurrencyCode.fromCode(currencyCode);
		log.info("외화 계좌 0원 송금 시작: accountNumber={}, currencyCode={}", accountNumber, currencyCode);

		try {
			validateNoPendingVerification(accountNumber, code);
			validateDailyAttemptLimit(accountNumber, code);

			VerificationTransaction transaction = createVerificationTransaction(accountNumber, code, verificationCode);
			verificationTransactionRepository.save(transaction);

			TransferResponse response = executeTransferRequest(transaction);

			if (isTransferSuccessful(response)) {
				updateTransactionWithSuccess(transaction, response);
				log.info("외화 계좌 송금 성공: txId={}, verification={}", transaction.getTransactionId(), response.getVerificationId());
				return transaction.getTransactionId();
			} else {
				updateTransactionWithFailure(transaction, response);
				throw new VerificationException();
			}
		} catch (VerificationException e) {
			throw e;
		} catch (Exception e) {
			log.error("외화 계좌 송금 중 예외 발생", e);
			throw new VerificationException();
		}
	}

	@Override
	public ProductType getSupportedAccountType() {
		return ProductType.MULTI_CURRENCY_SAVINGS;
	}


	private TransferResponse executeTransferRequest(VerificationTransaction transaction) {
		String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

		BigDecimal amount = verificationTransferProperties.getMinimumAmount(transaction.getCurrencyCode().getCode());

		TransferRequest request = TransferRequest.newBuilder()
			.setTransactionId(transaction.getTransactionId())
			.setFromAccount(verificationTransferProperties.getFromAccount(transaction.getCurrencyCode()))
			.setToAccount(transaction.getAccountNumber())
			.setCurrency(transaction.getCurrencyCode().getCode())
			.setAmount(convertAmountToInt64(amount))
			.setRequestDatetime(dateTime)
			.setMemo(transaction.getTransferMemo())
			.build();

		return grpcClient.sendTransfer(request);
	}

	private Long convertAmountToInt64(BigDecimal amount) {
		if (amount == null) throw new MissingAmountException();
		return amount.multiply(BigDecimal.valueOf(100)).longValue();
	}

	private void validateNoPendingVerification(String accountNumber, CurrencyCode currencyCode) {
		verificationTransactionRepository
			.findByAccountNumberAndCurrencyCodeAndStatus(accountNumber, currencyCode, VerificationStatus.PENDING)
			.ifPresent(existing -> {
				if (!existing.isExpired()) {
					throw new DuplicateVerificationInProgressException();
				}
			});
	}

	private void validateDailyAttemptLimit(String accountNumber, CurrencyCode currencyCode) {
		LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
		long failedAttempts = verificationTransactionRepository
			.countByAccountNumberAndCurrencyCodeAndStatusAndCreatedAtAfter(accountNumber, currencyCode, VerificationStatus.FAILED, today);

		int max = verificationTransferProperties.getMaxDailyAttempts();
		if (failedAttempts >= max) {
			throw new DailyAttemptLimitExceededException();
		}
	}

	private VerificationTransaction createVerificationTransaction(String accountNumber, CurrencyCode currencyCode, String code) {
		String txId = generateTransactionId(currencyCode);
		String memo = verificationTransferProperties.createMemo(code);

		return VerificationTransaction.builder()
			.transactionId(txId)
			.accountNumber(accountNumber)
			.currencyCode(currencyCode)
			.verificationCode(code)
			.status(VerificationStatus.PENDING)
			.attemptCount(0)
			.maxAttempts(3)
			.transferMemo(memo)
			.expiredAt(LocalDateTime.now().plusMinutes(10))
			.build();
	}

	private void updateTransactionWithSuccess(VerificationTransaction transaction, TransferResponse response) {
		transaction.updateTransferInfo(response.getTransactionId(), transaction.getTransferMemo(), LocalDateTime.now());
		verificationTransactionRepository.save(transaction);
	}

	private void updateTransactionWithFailure(VerificationTransaction transaction, TransferResponse response) {
		transaction.markAsFailed("TRANSFER_FAILED", response.getError());
		verificationTransactionRepository.save(transaction);
	}

	private String generateTransactionId(CurrencyCode currencyCode) {
		String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
		String random = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
		return currencyCode.getCode() + "-" + time + "-" + random;
	}

	private boolean isTransferSuccessful(TransferResponse response) {
		return response != null && response.getSuccess();
	}
}

