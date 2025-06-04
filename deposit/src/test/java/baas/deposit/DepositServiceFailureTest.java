package baas.deposit;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.deposit.entity.Deposit;
import baas.deposit.entity.DepositStatus;
import baas.deposit.grpc.service.DepositRequestValidator;
import baas.deposit.repository.DepositRepository;
import baas.deposit.service.AccountDepositService;
import baas.deposit.service.DepositService;
import baas.grpc.account.deposit.DepositRequest;

@ExtendWith(MockitoExtension.class)
@DisplayName("DepositService 실패 케이스 테스트")
class DepositServiceFailureTest {

	@InjectMocks
	private DepositService depositService;

	@Mock
	private DepositRepository depositRepository;

	@Mock
	private AccountDepositService accountDepositService;

	@Mock
	private DepositRequestValidator depositRequestValidator;

	@Captor
	private ArgumentCaptor<Deposit> depositCaptor;


	private DepositRequest validRequest;
	private static final String DEPOSIT_ID = "DEP202406040001";
	private static final String ACCOUNT_NUMBER = "1234567890";

	@BeforeEach
	void setUp() {
		validRequest = DepositRequest.newBuilder()
			.setAccountNumber(ACCOUNT_NUMBER)
			.setCurrency("KRW")
			.setAmount(100000L) // 1000.00원
			.setTransactionId("TXN001")
			.setPurpose("입금")
			.setRequesterSystem("MOBILE")
			.setRequestDatetime("2024-06-04 14:30:00")
			.build();
	}

	@Nested
	@DisplayName("검증 실패 케이스")
	class ValidationFailureCases {

		@Test
		@DisplayName("계좌번호 누락 - IllegalArgumentException")
		void processDeposit_MissingAccountNumber_ThrowsIllegalArgumentException() {
			// given
			String errorMessage = "계좌번호는 필수입니다";
			willThrow(new IllegalArgumentException(errorMessage))
				.given(depositRequestValidator).validate(validRequest);

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);

			// 실패 기록이 저장되는지 확인
			verify(depositRepository).save(argThat(deposit ->
				deposit.getDepositId().equals(DEPOSIT_ID) &&
					deposit.getStatus() == DepositStatus.FAILED &&
					deposit.getErrorMessage().equals(errorMessage)
			));

			// 계좌 처리는 호출되지 않아야 함
			verify(accountDepositService, never()).processAccountDeposit(any(), any(), any());
		}

		@Test
		@DisplayName("통화 코드 누락 - IllegalArgumentException")
		void processDeposit_MissingCurrency_ThrowsIllegalArgumentException() {
			// given
			String errorMessage = "통화코드는 필수입니다";
			willThrow(new IllegalArgumentException(errorMessage))
				.given(depositRequestValidator).validate(validRequest);

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);

			// 실패 기록 저장 확인
			verify(depositRepository).save(argThat(deposit ->
				deposit.getStatus() == DepositStatus.FAILED &&
					deposit.getErrorMessage().equals(errorMessage)
			));
		}


		@Test
		@DisplayName("입금액이 0 미만 - IllegalArgumentException")
		void processDeposit_InvalidAmount_ThrowsIllegalArgumentException() {
			// given
			String errorMessage = "입금액은 0보다 같거나 커야 합니다";
			willThrow(new IllegalArgumentException(errorMessage))
				.given(depositRequestValidator).validate(validRequest);

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);

			// 실패 기록 저장 확인
			verify(depositRepository).save(argThat(deposit ->
				deposit.getStatus() == DepositStatus.FAILED &&
					deposit.getErrorMessage().equals(errorMessage)
			));
		}
	}

	@Nested
	@DisplayName("계좌 처리 실패 케이스")
	class AccountProcessingFailureCases {

		@Test
		@DisplayName("계좌를 찾을 수 없음 - IllegalArgumentException")
		void processDeposit_AccountNotFound_ThrowsIllegalArgumentException() {
			// given
			String errorMessage = "계좌를 찾을 수 없습니다";
			given(accountDepositService.processAccountDeposit(
				eq(ACCOUNT_NUMBER), eq(CurrencyCode.KRW), any(BigDecimal.class)))
				.willThrow(new IllegalArgumentException(errorMessage));

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);

			// 검증이 먼저 호출되었는지 확인
			verify(depositRequestValidator).validate(validRequest);

			// 실패 기록 저장 확인
			verify(depositRepository).save(argThat(deposit ->
				deposit.getDepositId().equals(DEPOSIT_ID) &&
					deposit.getStatus() == DepositStatus.FAILED &&
					deposit.getErrorMessage().equals(errorMessage) &&
					deposit.getAmount().equals(new BigDecimal("1000.00")) &&
					deposit.getCurrencyCode() == CurrencyCode.KRW
			));
		}

		@Test
		@DisplayName("지원하지 않는 통화 - IllegalArgumentException")
		void processDeposit_UnsupportedCurrency_ThrowsIllegalArgumentException() {
			// given
			String errorMessage = "지원하지 않는 통화입니다: XXX";
			given(accountDepositService.processAccountDeposit(
				eq(ACCOUNT_NUMBER), eq(CurrencyCode.KRW), any(BigDecimal.class)))
				.willThrow(new IllegalArgumentException(errorMessage));

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);

			// 실패 기록 저장 확인
			verify(depositRepository).save(argThat(deposit ->
				deposit.getStatus() == DepositStatus.FAILED &&
					deposit.getErrorMessage().equals(errorMessage)
			));
		}

		@Test
		@DisplayName("계좌 상태 오류 - IllegalArgumentException")
		void processDeposit_InvalidAccountStatus_ThrowsIllegalArgumentException() {
			// given
			String errorMessage = "계좌가 폐쇄 상태입니다";
			given(accountDepositService.processAccountDeposit(
				eq(ACCOUNT_NUMBER), eq(CurrencyCode.KRW), any(BigDecimal.class)))
				.willThrow(new IllegalArgumentException(errorMessage));

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);

			// 실패 기록 저장 확인
			verify(depositRepository).save(argThat(deposit ->
				deposit.getStatus() == DepositStatus.FAILED &&
					deposit.getErrorMessage().equals(errorMessage)
			));
		}

		@Test
		@DisplayName("입금 한도 초과 - IllegalArgumentException")
		void processDeposit_DepositLimitExceeded_ThrowsIllegalArgumentException() {
			// given
			String errorMessage = "일일 입금 한도를 초과했습니다";
			given(accountDepositService.processAccountDeposit(
				eq(ACCOUNT_NUMBER), eq(CurrencyCode.KRW), any(BigDecimal.class)))
				.willThrow(new IllegalArgumentException(errorMessage));

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);

			// 실패 기록 저장 확인
			verify(depositRepository).save(argThat(deposit ->
				deposit.getStatus() == DepositStatus.FAILED &&
					deposit.getErrorMessage().equals(errorMessage)
			));
		}

		@Test
		@DisplayName("계좌 잔액 한도 초과 - IllegalArgumentException")
		void processDeposit_BalanceLimitExceeded_ThrowsIllegalArgumentException() {
			// given
			String errorMessage = "계좌 잔액 한도를 초과합니다";
			given(accountDepositService.processAccountDeposit(
				eq(ACCOUNT_NUMBER), eq(CurrencyCode.KRW), any(BigDecimal.class)))
				.willThrow(new IllegalArgumentException(errorMessage));

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);

			// 실패 기록 저장 확인
			verify(depositRepository).save(argThat(deposit ->
				deposit.getStatus() == DepositStatus.FAILED &&
					deposit.getErrorMessage().equals(errorMessage)
			));
		}
	}

	@Nested
	@DisplayName("기록 저장 실패 케이스")
	class RecordSavingFailureCases {

		@Test
		@DisplayName("성공 기록 저장 실패 - 예외 발생하지 않음")
		void processDeposit_SuccessRecordSavingFailed_DoesNotThrowException() {
			// given
			given(accountDepositService.processAccountDeposit(
				eq(ACCOUNT_NUMBER), eq(CurrencyCode.KRW), any(BigDecimal.class)))
				.willReturn(ACCOUNT_NUMBER);

			willThrow(new RuntimeException("DB 저장 실패"))
				.given(depositRepository).save(argThat(deposit ->
					deposit.getStatus() == DepositStatus.SUCCESS));

			// when & then
			// 기록 저장 실패는 예외를 던지지 않아야 함 (내부에서 처리됨)
			assertThatCode(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.doesNotThrowAnyException();

			// 계좌 처리는 정상적으로 호출되었는지 확인
			verify(accountDepositService).processAccountDeposit(
				ACCOUNT_NUMBER, CurrencyCode.KRW, new BigDecimal("1000.00"));
		}

		@Test
		@DisplayName("실패 기록 저장도 실패 - 원본 예외는 유지")
		void processDeposit_FailureRecordSavingAlsoFailed_KeepsOriginalException() {
			// given
			String originalError = "계좌를 찾을 수 없습니다";
			given(accountDepositService.processAccountDeposit(any(), any(), any()))
				.willThrow(new IllegalArgumentException(originalError));

			willThrow(new RuntimeException("기록 저장도 실패"))
				.given(depositRepository).save(any(Deposit.class));

			// when & then
			// 원본 예외가 던져져야 함
			assertThatThrownBy(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(originalError);

			// 기록 저장은 두 번 시도되어야 함 (성공용 1번, 실패용 1번)
			//verify(depositRepository).save(argThat(d -> d.getStatus() == DepositStatus.SUCCESS));
			verify(depositRepository).save(argThat(d -> d.getStatus() == DepositStatus.FAILED));

		}
	}

	@Nested
	@DisplayName("경계값 및 특수 케이스")
	class EdgeCasesAndSpecialScenarios {

		@Test
		@DisplayName("금액이 0인 경우 - 예외 없이 정상 처리")
		void processDeposit_ZeroAmount_ShouldProcessSuccessfully() {
			// given
			DepositRequest zeroAmountRequest = validRequest.toBuilder()
				.setAmount(0L)
				.build();

			// when
			depositService.processDeposit(zeroAmountRequest, DEPOSIT_ID);

			// then
			verify(depositRepository).save(depositCaptor.capture());

			Deposit saved = depositCaptor.getValue();
			System.out.println("Saved amount: " + saved.getAmount());
			System.out.println("Saved status: " + saved.getStatus());

			assertThat(saved.getAmount().compareTo(BigDecimal.ZERO)).isZero();
			assertThat(saved.getStatus()).isEqualTo(DepositStatus.SUCCESS);

		}


		@Test
		@DisplayName("음수 금액인 경우 - IllegalArgumentException")
		void processDeposit_NegativeAmount_ThrowsIllegalArgumentException() {
			// given
			DepositRequest negativeAmountRequest = validRequest.toBuilder()
				.setAmount(-10000L)
				.build();

			String errorMessage = "입금액은 음수일 수 없습니다";
			willThrow(new IllegalArgumentException(errorMessage))
				.given(depositRequestValidator).validate(negativeAmountRequest);

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(negativeAmountRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);

			// 실패 기록에서 금액이 0으로 저장되는지 확인 (음수는 0으로 처리)
			verify(depositRepository).save(argThat(deposit ->
				deposit.getAmount().equals(BigDecimal.ZERO) &&
					deposit.getErrorMessage().equals(errorMessage)
			));
		}

		@Test
		@DisplayName("통화 코드가 빈 문자열인 경우 - IllegalArgumentException")
		void processDeposit_EmptyCurrency_ThrowsIllegalArgumentException() {
			// given
			DepositRequest emptyCurrencyRequest = validRequest.toBuilder()
				.setCurrency("")
				.build();

			String errorMessage = "통화코드는 필수입니다";
			willThrow(new IllegalArgumentException(errorMessage))
				.given(depositRequestValidator).validate(emptyCurrencyRequest);

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(emptyCurrencyRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);

			// 실패 기록에서 통화 코드가 null로 저장되는지 확인
			verify(depositRepository).save(argThat(deposit ->
				deposit.getCurrencyCode() == null &&
					deposit.getErrorMessage().equals(errorMessage)
			));
		}

		@Test
		@DisplayName("계좌번호가 빈 문자열인 경우 - IllegalArgumentException")
		void processDeposit_EmptyAccountNumber_ThrowsIllegalArgumentException() {
			// given
			DepositRequest emptyAccountRequest = validRequest.toBuilder()
				.setAccountNumber("")
				.build();

			String errorMessage = "계좌번호는 필수입니다";
			willThrow(new IllegalArgumentException(errorMessage))
				.given(depositRequestValidator).validate(emptyAccountRequest);

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(emptyAccountRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);

			// 실패 기록에서 빈 계좌번호가 저장되는지 확인
			verify(depositRepository).save(argThat(deposit ->
				deposit.getAccountNumber().equals("") &&
					deposit.getErrorMessage().equals(errorMessage)
			));
		}

		@Test
		@DisplayName("거래 ID가 null인 경우 - IllegalArgumentException")
		void processDeposit_NullTransactionId_ThrowsIllegalArgumentException() {
			// given
			DepositRequest nullTxnIdRequest = validRequest.toBuilder()
				.clearTransactionId()
				.build();

			String errorMessage = "거래 ID는 필수입니다";
			willThrow(new IllegalArgumentException(errorMessage))
				.given(depositRequestValidator).validate(nullTxnIdRequest);

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(nullTxnIdRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);
		}
	}

	@Nested
	@DisplayName("비즈니스 로직 실패 케이스")
	class BusinessLogicFailureCases {

		@Test
		@DisplayName("KRW 계좌에 외화 입금 시도 - IllegalArgumentException")
		void processDeposit_ForeignCurrencyToKrwAccount_ThrowsIllegalArgumentException() {
			// given
			String errorMessage = "KRW 계좌에는 원화만 입금 가능합니다";
			given(accountDepositService.processAccountDeposit(
				eq(ACCOUNT_NUMBER), eq(CurrencyCode.KRW), any(BigDecimal.class)))
				.willThrow(new IllegalArgumentException(errorMessage));

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);
		}

		@Test
		@DisplayName("계좌 거래 정지 상태 - IllegalArgumentException")
		void processDeposit_AccountTransactionSuspended_ThrowsIllegalArgumentException() {
			// given
			String errorMessage = "해당 계좌는 거래 정지 상태입니다";
			given(accountDepositService.processAccountDeposit(
				eq(ACCOUNT_NUMBER), eq(CurrencyCode.KRW), any(BigDecimal.class)))
				.willThrow(new IllegalArgumentException(errorMessage));

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);
		}

		@Test
		@DisplayName("최소 입금액 미달 - IllegalArgumentException")
		void processDeposit_BelowMinimumAmount_ThrowsIllegalArgumentException() {
			// given
			String errorMessage = "최소 입금액은 1,000원입니다";
			given(accountDepositService.processAccountDeposit(
				eq(ACCOUNT_NUMBER), eq(CurrencyCode.KRW), any(BigDecimal.class)))
				.willThrow(new IllegalArgumentException(errorMessage));

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);
		}
	}

	@Nested
	@DisplayName("시스템 관련 실패")
	class SystemRelatedFailures {

		@Test
		@DisplayName("데이터베이스 연결 실패로 인한 IllegalArgumentException")
		void processDeposit_DatabaseConnectionFailure_ThrowsIllegalArgumentException() {
			// given
			String errorMessage = "시스템 오류가 발생했습니다. 잠시 후 다시 시도해주세요";
			given(accountDepositService.processAccountDeposit(any(), any(), any()))
				.willThrow(new IllegalArgumentException(errorMessage));

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);

			// 실패 기록 저장 시도 확인
			verify(depositRepository).save(argThat(deposit ->
				deposit.getStatus() == DepositStatus.FAILED &&
					deposit.getErrorMessage().equals(errorMessage)
			));
		}

		@Test
		@DisplayName("트랜잭션 타임아웃으로 인한 IllegalArgumentException")
		void processDeposit_TransactionTimeout_ThrowsIllegalArgumentException() {
			// given
			String errorMessage = "처리 시간이 초과되었습니다. 다시 시도해주세요";
			given(accountDepositService.processAccountDeposit(any(), any(), any()))
				.willThrow(new IllegalArgumentException(errorMessage));

			// when & then
			assertThatThrownBy(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage(errorMessage);
		}
	}
}
