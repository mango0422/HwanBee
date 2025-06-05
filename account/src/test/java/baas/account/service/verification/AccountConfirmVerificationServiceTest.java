package baas.account.service.verification;

import static baas.accountdomain.global.constants.VerificationConstants.*;


import static org.assertj.core.api.Assertions.*;

import static org.mockito.BDDMockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import baas.account.dto.request.VerificationConfirmReqDto;
import baas.account.dto.response.VerificationConfirmResDto;
import baas.account.service.account.FcyAccountService;
import baas.account.service.account.KrwAccountService;
import baas.account.service.facade.AccountOwnershipFacade;
import baas.accountdomain.entity.common.AccountStatus;
import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.entity.common.VerificationStatus;
import baas.accountdomain.entity.common.VerificationTransaction;
import baas.accountdomain.entity.fcy.FcyAccount;
import baas.accountdomain.entity.krw.KrwAccount;
import baas.accountdomain.global.exception.account.AccountOwnershipMismatchException;
import baas.accountdomain.global.exception.errorCode.AccountErrorCode;
import baas.accountdomain.global.exception.errorCode.VerificationErrorCode;
import baas.accountdomain.global.exception.verification.VerificationException;
import baas.accountdomain.repository.common.VerificationTransactionRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("AccountConfirmVerificationService 테스트")
class AccountConfirmVerificationServiceTest {

	@InjectMocks
	private AccountConfirmVerificationService verificationService;

	@Mock
	private VerificationTransactionRepository verificationTransactionRepository;

	@Mock
	private AccountOwnershipFacade ownershipFacade;

	@Mock
	private KrwAccountService krwAccountService;

	@Mock
	private FcyAccountService fcyAccountService;

	private static final Long USER_ID = 12345L;
	private static final String TRANSACTION_ID = "KRW-20240521143000-A1B2C3D4";
	private static final String ACCOUNT_NUMBER = "1234567890";
	private static final String VERIFICATION_CODE = "1234";
	private static final String INPUT_CODE = "1234";
	private static final String WRONG_INPUT_CODE = "5678";

	private VerificationTransaction krwTransaction;
	private VerificationTransaction fcyTransaction;
	private KrwAccount krwAccount;
	private FcyAccount fcyAccount;
	private VerificationConfirmReqDto validRequest;

	@BeforeEach
	void setUp() {
		// KRW 거래 설정
		krwTransaction = createVerificationTransaction(CurrencyCode.KRW, VerificationStatus.PENDING);

		// FCY 거래 설정
		fcyTransaction = createVerificationTransaction(CurrencyCode.USD, VerificationStatus.PENDING);

		// 계좌 설정
		krwAccount = createKrwAccount();
		fcyAccount = createFcyAccount();

		// 요청 DTO 설정
		validRequest = new VerificationConfirmReqDto(TRANSACTION_ID, INPUT_CODE);
	}

	@Nested
	@DisplayName("정상 케이스")
	class SuccessfulCases {

		@Test
		@DisplayName("KRW 계좌 인증 성공")
		void confirmVerification_KrwAccount_Success() {
			// given
			given(verificationTransactionRepository.findByTransactionId(TRANSACTION_ID))
				.willReturn(Optional.of(krwTransaction));
			given(krwAccountService.getByAccountNumber(ACCOUNT_NUMBER))
				.willReturn(krwAccount);

			// when
			VerificationConfirmResDto result = verificationService.confirmVerification(USER_ID, validRequest);

			// then
			assertThat(result.verified()).isTrue();
			assertThat(result.accountNumber()).isEqualTo(ACCOUNT_NUMBER);
			assertThat(result.currencyCode()).isEqualTo("KRW");
			assertThat(result.message()).isEqualTo(VERIFICATION_SUCCESS);

			// verify 상태 업데이트
			verify(verificationTransactionRepository, times(1)).save(krwTransaction);
			assertThat(krwTransaction.getStatus()).isEqualTo(VerificationStatus.VERIFIED);
			assertThat(krwTransaction.getAttemptCount()).isEqualTo(1);
		}

		@Test
		@DisplayName("FCY 계좌 인증 성공")
		void confirmVerification_FcyAccount_Success() {
			// given
			given(verificationTransactionRepository.findByTransactionId(TRANSACTION_ID))
				.willReturn(Optional.of(fcyTransaction));
			given(fcyAccountService.getByAccountNumber(ACCOUNT_NUMBER))
				.willReturn(fcyAccount);

			// when
			VerificationConfirmResDto result = verificationService.confirmVerification(USER_ID, validRequest);

			// then
			assertThat(result.verified()).isTrue();
			assertThat(result.accountNumber()).isEqualTo(ACCOUNT_NUMBER);
			assertThat(result.currencyCode()).isEqualTo("USD");
			assertThat(result.message()).isEqualTo(VERIFICATION_SUCCESS);
		}

		@Test
		@DisplayName("이미 인증 완료된 거래 - 성공 응답 반환")
		void confirmVerification_AlreadyVerified_Success() {
			// given
			krwTransaction = createVerificationTransaction(CurrencyCode.KRW, VerificationStatus.VERIFIED);
			given(verificationTransactionRepository.findByTransactionId(TRANSACTION_ID))
				.willReturn(Optional.of(krwTransaction));
			given(krwAccountService.getByAccountNumber(ACCOUNT_NUMBER))
				.willReturn(krwAccount);

			// when
			VerificationConfirmResDto result = verificationService.confirmVerification(USER_ID, validRequest);

			// then
			assertThat(result.verified()).isTrue();
			assertThat(result.message()).isEqualTo(ALREADY_VERIFIED);

			// 시도 횟수는 증가하지 않아야 함
			assertThat(krwTransaction.getAttemptCount()).isEqualTo(0);
		}
	}

	@Nested
	@DisplayName("실패 케이스")
	class FailureCases {

		@Test
		@DisplayName("거래 ID가 존재하지 않음")
		void confirmVerification_TransactionNotFound_ThrowsException() {
			// given
			given(verificationTransactionRepository.findByTransactionId(TRANSACTION_ID))
				.willReturn(Optional.empty());

			// when & then
			Throwable thrown = catchThrowable(() -> verificationService.confirmVerification(USER_ID, validRequest));

			assertThat(thrown).isInstanceOf(VerificationException.class);
			assertThat(((VerificationException) thrown).getErrorCode())
				.isEqualTo(VerificationErrorCode.VERIFICATION_FAILED);
		}

		@Test
		@DisplayName("계좌 소유권 불일치")
		void confirmVerification_OwnershipMismatch_ThrowsException() {
			// given
			given(verificationTransactionRepository.findByTransactionId(TRANSACTION_ID))
				.willReturn(Optional.of(krwTransaction));
			willThrow(new AccountOwnershipMismatchException())
				.given(ownershipFacade)
				.validateUserAccountOwnership(USER_ID, ACCOUNT_NUMBER, "KRW");

			// when
			Throwable thrown = catchThrowable(() -> verificationService.confirmVerification(USER_ID, validRequest));

			// then
			assertThat(thrown).isInstanceOf(AccountOwnershipMismatchException.class);
			assertThat(((AccountOwnershipMismatchException) thrown).getErrorCode())
				.isEqualTo(AccountErrorCode.ACCOUNT_OWNERSHIP_MISMATCH);
		}

		@Test
		@DisplayName("인증 시간 만료")
		void confirmVerification_Expired_ReturnsFailure() {
			// given
			krwTransaction = createExpiredTransaction();
			given(verificationTransactionRepository.findByTransactionId(TRANSACTION_ID))
				.willReturn(Optional.of(krwTransaction));

			// when
			VerificationConfirmResDto result = verificationService.confirmVerification(USER_ID, validRequest);

			// then
			assertThat(result.verified()).isFalse();
			assertThat(result.message()).isEqualTo(VERIFICATION_EXPIRED);
			assertThat(krwTransaction.getStatus()).isEqualTo(VerificationStatus.EXPIRED);
			verify(verificationTransactionRepository).save(krwTransaction);
		}

		@Test
		@DisplayName("최대 시도 횟수 초과")
		void confirmVerification_MaxAttemptsExceeded_ReturnsFailure() {
			// given
			krwTransaction = createMaxAttemptsExceededTransaction();
			given(verificationTransactionRepository.findByTransactionId(TRANSACTION_ID))
				.willReturn(Optional.of(krwTransaction));

			// when
			VerificationConfirmResDto result = verificationService.confirmVerification(USER_ID, validRequest);

			// then
			assertThat(result.verified()).isFalse();
			assertThat(result.message()).isEqualTo(MAX_ATTEMPTS_EXCEEDED);
			assertThat(krwTransaction.getStatus()).isEqualTo(VerificationStatus.FAILED);
		}

		@Test
		@DisplayName("인증코드 불일치 - 재시도 가능")
		void confirmVerification_WrongCode_RetryAvailable() {
			// given
			VerificationConfirmReqDto wrongRequest = new VerificationConfirmReqDto(TRANSACTION_ID, WRONG_INPUT_CODE);
			given(verificationTransactionRepository.findByTransactionId(TRANSACTION_ID))
				.willReturn(Optional.of(krwTransaction));

			// when
			VerificationConfirmResDto result = verificationService.confirmVerification(USER_ID, wrongRequest);

			// then
			assertThat(result.verified()).isFalse();
			assertThat(result.message()).contains("인증코드가 일치하지 않습니다");
			assertThat(result.message()).contains("남은 시도: 2회");
			assertThat(krwTransaction.getAttemptCount()).isEqualTo(1);
			assertThat(krwTransaction.getStatus()).isEqualTo(VerificationStatus.PENDING);
		}

		@Test
		@DisplayName("인증코드 불일치 - 최종 실패")
		void confirmVerification_WrongCode_FinalFailure() {
			// given
			krwTransaction.setAttemptCount(2); // 이미 2번 시도
			VerificationConfirmReqDto wrongRequest = new VerificationConfirmReqDto(TRANSACTION_ID, WRONG_INPUT_CODE);
			given(verificationTransactionRepository.findByTransactionId(TRANSACTION_ID))
				.willReturn(Optional.of(krwTransaction));

			// when
			VerificationConfirmResDto result = verificationService.confirmVerification(USER_ID, wrongRequest);

			// then
			assertThat(result.verified()).isFalse();
			assertThat(result.message()).isEqualTo(MAX_ATTEMPTS_EXCEEDED);
			assertThat(krwTransaction.getStatus()).isEqualTo(VerificationStatus.FAILED);
		}

		@Test
		@DisplayName("계좌 정보 조회 실패 - KRW")
		void confirmVerification_AccountInfoNotFound_Krw() {
			// given
			given(verificationTransactionRepository.findByTransactionId(TRANSACTION_ID))
				.willReturn(Optional.of(krwTransaction));
			given(krwAccountService.getByAccountNumber(ACCOUNT_NUMBER))
				.willReturn(null);

			// when
			VerificationConfirmResDto result = verificationService.confirmVerification(USER_ID, validRequest);

			// then
			assertThat(result.verified()).isFalse();
			assertThat(result.message()).isEqualTo(ACCOUNT_INFO_NOT_FOUND);
		}

		@Test
		@DisplayName("계좌 정보 조회 실패 - FCY")
		void confirmVerification_AccountInfoNotFound_Fcy() {
			// given
			given(verificationTransactionRepository.findByTransactionId(TRANSACTION_ID))
				.willReturn(Optional.of(fcyTransaction));
			given(fcyAccountService.getByAccountNumber(ACCOUNT_NUMBER))
				.willReturn(null);

			// when
			VerificationConfirmResDto result = verificationService.confirmVerification(USER_ID, validRequest);

			// then
			assertThat(result.verified()).isFalse();
			assertThat(result.message()).isEqualTo(ACCOUNT_INFO_NOT_FOUND);
		}
	}

	@Nested
	@DisplayName("예외 상황")
	class ExceptionCases {

		@Test
		@DisplayName("예상치 못한 예외 발생")
		void confirmVerification_UnexpectedException_ThrowsVerificationException() {
			// given
			given(verificationTransactionRepository.findByTransactionId(TRANSACTION_ID))
				.willThrow(new RuntimeException("Database error"));

			// when
			Throwable thrown = catchThrowable(() -> verificationService.confirmVerification(USER_ID, validRequest));

			// then
			assertThat(thrown).isInstanceOf(VerificationException.class);
			assertThat(((VerificationException) thrown).getErrorCode())
				.isEqualTo(VerificationErrorCode.VERIFICATION_FAILED);
		}

		@Test
		@DisplayName("계좌 서비스에서 예외 발생")
		void confirmVerification_AccountServiceException_ReturnsFailure() {
			// given
			given(verificationTransactionRepository.findByTransactionId(TRANSACTION_ID))
				.willReturn(Optional.of(krwTransaction));
			given(krwAccountService.getByAccountNumber(ACCOUNT_NUMBER))
				.willThrow(new RuntimeException("Account service error"));

			// when
			VerificationConfirmResDto result = verificationService.confirmVerification(USER_ID, validRequest);

			// then
			assertThat(result.verified()).isFalse();
			assertThat(result.message()).isEqualTo(ACCOUNT_INFO_NOT_FOUND);
		}
	}

	// 헬퍼 메서드들
	private VerificationTransaction createVerificationTransaction(CurrencyCode currencyCode, VerificationStatus status) {
		VerificationTransaction transaction = VerificationTransaction.builder()
			.transactionId(TRANSACTION_ID)
			.accountNumber(ACCOUNT_NUMBER)
			.currencyCode(currencyCode)
			.verificationCode(VERIFICATION_CODE)
			.status(status)
			.attemptCount(0)
			.maxAttempts(3)
			.transferMemo("인증 메모")
			.expiredAt(LocalDateTime.now().plusMinutes(10))
			.build();

		return transaction;
	}

	private VerificationTransaction createExpiredTransaction() {
		VerificationTransaction transaction = createVerificationTransaction(CurrencyCode.KRW, VerificationStatus.PENDING);
		transaction.setExpiredAt(LocalDateTime.now().minusMinutes(60));
		return transaction;
	}

	private VerificationTransaction createMaxAttemptsExceededTransaction() {
		VerificationTransaction transaction = createVerificationTransaction(CurrencyCode.KRW, VerificationStatus.PENDING);
		transaction.setAttemptCount(3); // 최대 시도 횟수 도달
		return transaction;
	}

	private KrwAccount createKrwAccount() {
		return KrwAccount.builder()
			.accountNumber(ACCOUNT_NUMBER)
			.userId(USER_ID)
			.accountName("테스트 계좌")
			.status(AccountStatus.OPEN)
			.currencyCode(CurrencyCode.KRW)
			.productCode("SAV001")
			.openDate(LocalDate.now())
			.build();
	}

	private FcyAccount createFcyAccount() {
		return FcyAccount.builder()
			.accountNumber(ACCOUNT_NUMBER)
			.userId(USER_ID)
			.accountName("Test Account")
			.status(AccountStatus.OPEN)
			.currencyCode(CurrencyCode.USD)
			.productCode("FCY001")
			.openDate(LocalDate.now())
			.build();
	}
}
