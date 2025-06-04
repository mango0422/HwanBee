package baas.account.service.verification;

import static baas.accountdomain.global.constants.VerificationConstants.*;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.account.dto.request.VerificationConfirmReqDto;
import baas.account.dto.response.AccountInfoDto;
import baas.account.dto.response.VerificationConfirmResDto;
import baas.account.service.account.FcyAccountService;
import baas.account.service.account.KrwAccountService;
import baas.account.service.facade.AccountOwnershipFacade;
import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.entity.common.VerificationStatus;
import baas.accountdomain.entity.common.VerificationTransaction;
import baas.accountdomain.global.exception.account.AccountOwnershipMismatchException;
import baas.accountdomain.global.exception.verification.VerificationException;
import baas.accountdomain.repository.common.VerificationTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountConfirmVerificationService {

	private final VerificationTransactionRepository verificationTransactionRepository;
	private final AccountOwnershipFacade ownershipFacade;
	private final KrwAccountService krwAccountService;
	private final FcyAccountService fcyAccountService;

	@Transactional
	public VerificationConfirmResDto confirmVerification(Long userId, VerificationConfirmReqDto dto) {
		try {
			log.info("인증 확인 시작: userId={}, transactionId={}", userId, dto.transactionId());

			// 1. 거래 조회 및 기본 검증
			VerificationTransaction transaction = findAndValidateTransaction(dto.transactionId());

			// 2. 사용자 소유권 확인
			validateUserOwnership(userId, transaction);

			// 3. 거래 상태 검증 (만료, 이미 성공한 거래 등)
			Optional<VerificationConfirmResDto> earlyReturn = validateTransactionState(transaction);
			if (earlyReturn.isPresent()) {
				return earlyReturn.get();
			}

			// 4. 인증 시도 처리
			return processVerificationAttempt(transaction, dto.inputCode());

		} catch (AccountOwnershipMismatchException e) {
			log.error("계좌 소유권 확인 실패: userId={}, transactionId={}", userId, dto.transactionId());
			throw new AccountOwnershipMismatchException();
		} catch (VerificationException e) {
			log.error("인증 확인 실패: {}", e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("인증 확인 중 예상치 못한 오류 발생: userId={}, transactionId={}",
				userId, dto.transactionId(), e);
			throw new VerificationException();
		}
	}

	/**
	 * 거래 조회 및 기본 검증
	 */
	private VerificationTransaction findAndValidateTransaction(String transactionId) {
		VerificationTransaction transaction = verificationTransactionRepository
			.findByTransactionId(transactionId)
			.orElseThrow(() -> new VerificationException());

		log.info("인증 거래 조회 완료: transactionId={}, status={}, attemptCount={}",
			transaction.getTransactionId(), transaction.getStatus(), transaction.getAttemptCount());

		return transaction;
	}

	/**
	 * 사용자 소유권 확인
	 */
	private void validateUserOwnership(Long userId, VerificationTransaction transaction) {
		ownershipFacade.validateUserAccountOwnership(
			userId,
			transaction.getAccountNumber(),
			transaction.getCurrencyCode().getCode()
		);
	}

	/**
	 * 거래 상태 검증 (만료, 완료 상태 등)
	 * @return 조기 반환할 응답이 있으면 Optional로 반환, 없으면 empty
	 */
	private Optional<VerificationConfirmResDto> validateTransactionState(VerificationTransaction transaction) {
		// 만료 시간 확인
		if (transaction.isExpired()) {
			return Optional.of(handleExpiredTransaction(transaction));
		}

		// 이미 성공한 거래인지 확인
		if (transaction.getStatus() == VerificationStatus.VERIFIED) {
			log.info("이미 인증 완료된 거래: transactionId={}", transaction.getTransactionId());
			return Optional.of(buildSuccessResponseWithAccountInfo(transaction, ALREADY_VERIFIED));
		}

		// 최대 시도 횟수 확인
		if (transaction.getAttemptCount() >= transaction.getMaxAttempts()) {
			return Optional.of(handleMaxAttemptsExceeded(transaction));
		}

		return Optional.empty(); // 정상 진행
	}

	/**
	 * 만료된 거래 처리
	 */
	private VerificationConfirmResDto handleExpiredTransaction(VerificationTransaction transaction) {
		log.warn("인증 거래 만료: transactionId={}, expiredAt={}",
			transaction.getTransactionId(), transaction.getExpiredAt());

		updateTransactionStatus(transaction, VerificationStatus.EXPIRED, ERROR_CODE_EXPIRED, VERIFICATION_EXPIRED);

		return VerificationConfirmResDto.failure(VERIFICATION_EXPIRED);
	}

	/**
	 * 최대 시도 횟수 초과 처리
	 */
	private VerificationConfirmResDto handleMaxAttemptsExceeded(VerificationTransaction transaction) {
		log.warn("최대 시도 횟수 초과: transactionId={}, attemptCount={}, maxAttempts={}",
			transaction.getTransactionId(), transaction.getAttemptCount(), transaction.getMaxAttempts());

		updateTransactionStatus(transaction, VerificationStatus.FAILED, ERROR_CODE_MAX_ATTEMPTS, MAX_ATTEMPTS_EXCEEDED);

		return VerificationConfirmResDto.failure(MAX_ATTEMPTS_EXCEEDED);
	}

	/**
	 * 인증 시도 처리 (코드 비교 및 결과 처리)
	 */
	private VerificationConfirmResDto processVerificationAttempt(VerificationTransaction transaction, String inputCode) {
		// 시도 횟수 증가
		transaction.incrementAttemptCount();

		// 인증코드 비교
		if (!isVerificationCodeMatch(transaction.getVerificationCode(), inputCode)) {
			return handleVerificationFailure(transaction, inputCode);
		}

		// 인증 성공 처리
		return handleVerificationSuccess(transaction);
	}

	/**
	 * 인증코드 매칭 확인
	 */
	private boolean isVerificationCodeMatch(String expected, String input) {
		return expected != null && expected.equals(input);
	}

	/**
	 * 인증 실패 처리
	 */
	private VerificationConfirmResDto handleVerificationFailure(VerificationTransaction transaction, String inputCode) {
		log.warn("인증코드 불일치: transactionId={}, inputCode={}, expectedCode={}",
			transaction.getTransactionId(), inputCode, transaction.getVerificationCode());

		verificationTransactionRepository.save(transaction); // 시도 횟수 저장

		int remainingAttempts = transaction.getMaxAttempts() - transaction.getAttemptCount();

		// 남은 시도 횟수가 없으면 최종 실패 처리
		if (remainingAttempts <= 0) {
			updateTransactionStatus(transaction, VerificationStatus.FAILED, ERROR_CODE_MAX_ATTEMPTS, MAX_ATTEMPTS_EXCEEDED);
			return VerificationConfirmResDto.failure(MAX_ATTEMPTS_EXCEEDED);
		}

		// 재시도 가능한 실패
		String failureMessage = String.format(VERIFICATION_CODE_MISMATCH, remainingAttempts);
		return VerificationConfirmResDto.failure(failureMessage);
	}

	/**
	 * 인증 성공 처리
	 */
	private VerificationConfirmResDto handleVerificationSuccess(VerificationTransaction transaction) {
		updateTransactionStatus(transaction, VerificationStatus.VERIFIED, null, null);

		log.info("인증 확인 성공: transactionId={}", transaction.getTransactionId());

		return buildSuccessResponseWithAccountInfo(transaction, VERIFICATION_SUCCESS);
	}

	/**
	 * 계좌 정보와 함께 성공 응답 생성
	 */
	private VerificationConfirmResDto buildSuccessResponseWithAccountInfo(VerificationTransaction transaction, String message) {
		try {
			AccountInfoDto accountInfo = getAccountInfo(transaction);
			return VerificationConfirmResDto.success(accountInfo, message);

		} catch (Exception e) {
			log.error("계좌 정보 조회 실패: accountNumber={}", transaction.getAccountNumber(), e);
			return VerificationConfirmResDto.failure(ACCOUNT_INFO_NOT_FOUND);
		}
	}

	/**
	 * 통화별 계좌 정보 조회
	 */
	private AccountInfoDto getAccountInfo(VerificationTransaction transaction) {
		String currencyCode = transaction.getCurrencyCode().getCode();
		String accountNumber = transaction.getAccountNumber();

		if (CurrencyCode.KRW.getCode().equals(currencyCode)) {
			return getKrwAccountInfo(accountNumber);
		} else {
			return getFcyAccountInfo(accountNumber);
		}
	}

	/**
	 * KRW 계좌 정보 조회
	 */
	private AccountInfoDto getKrwAccountInfo(String accountNumber) {
		return Optional.ofNullable(krwAccountService.getByAccountNumber(accountNumber))
			.map(AccountInfoDto::fromKrwAccount)
			.orElseThrow(() -> {
				log.warn("KRW 계좌 정보가 없습니다: accountNumber={}", accountNumber);
				return new VerificationException();
			});
	}

	/**
	 * FCY 계좌 정보 조회
	 */
	private AccountInfoDto getFcyAccountInfo(String accountNumber) {
		return Optional.ofNullable(fcyAccountService.getByAccountNumber(accountNumber))
			.map(AccountInfoDto::fromFcyAccount)
			.orElseThrow(() -> {
				log.warn("외화 계좌 정보가 없습니다: accountNumber={}", accountNumber);
				return new VerificationException();
			});
	}

	/**
	 * 거래 상태 업데이트 공통 메서드
	 */
	private void updateTransactionStatus(VerificationTransaction transaction, VerificationStatus status,
		String errorCode, String errorMessage) {
		switch (status) {
			case VERIFIED -> transaction.markAsVerified();
			case FAILED -> transaction.markAsFailed(errorCode, errorMessage);
			case EXPIRED -> transaction.markAsExpired();
			default -> throw new IllegalArgumentException("지원하지 않는 상태입니다: " + status);
		}
		verificationTransactionRepository.save(transaction);
	}
}
