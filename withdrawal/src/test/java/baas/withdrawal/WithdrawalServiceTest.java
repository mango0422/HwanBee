package baas.withdrawal;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import baas.withdrawal.grpc.service.WithdrawalRequestValidator;
import baas.withdrawal.service.WithdrawService;
import baas.withdrawal.repository.WithdrawalRepository;


import baas.accountdomain.entity.common.CurrencyCode;
import baas.grpc.account.withdrawal.WithdrawRequest;
import baas.withdrawal.entity.WithdrawalStatus;
import baas.withdrawal.service.AccountWithdrawService;

@ExtendWith(MockitoExtension.class)
@DisplayName("WithdrawService 테스트")
class WithdrawalServiceTest {

	@InjectMocks
	private WithdrawService WithdrawService;

	@Mock
	private WithdrawalRepository WithdrawRepository;

	@Mock
	private AccountWithdrawService accountWithdrawService;

	@Mock
	private WithdrawalRequestValidator withdrawRequestValidator;


	private WithdrawRequest validRequest;
	private static final String Withdraw_ID = "WIT202405210001";
	private static final String ACCOUNT_NUMBER = "1234567890";

	@BeforeEach
	void setUp() {
		validRequest = WithdrawRequest.newBuilder()
			.setAccountNumber(ACCOUNT_NUMBER)
			.setCurrency("KRW")
			.setAmount(100000L) // 1000.00원
			.setTransactionId("TXN001")
			.setPurpose("출금")
			.setRequesterSystem("MOBILE")
			.setRequestDatetime("2024-05-21 14:30:00")
			.build();
	}

	@Nested
	@DisplayName("정상 케이스")
	class SuccessCases {

		@Test
		@DisplayName("KRW 계좌 출금 성공")
		void processWithdraw_KrwAccount_Success() {
			// given
			given(accountWithdrawService.processAccountWithdraw(
				eq(ACCOUNT_NUMBER), eq(CurrencyCode.KRW), any(BigDecimal.class)))
				.willReturn(ACCOUNT_NUMBER);

			// when
			assertThatCode(() -> WithdrawService.processWithdraw(validRequest, Withdraw_ID))
				.doesNotThrowAnyException();

			// then
			verify(accountWithdrawService).processAccountWithdraw(
				ACCOUNT_NUMBER, CurrencyCode.KRW, new BigDecimal("1000.00"));
			verify(WithdrawRepository).save(argThat(Withdraw ->
				Withdraw.getWithdrawalId().equals(Withdraw_ID) &&
					Withdraw.getStatus() == WithdrawalStatus.SUCCESS
			));
		}

		@Test
		@DisplayName("FCY 계좌 출금 성공")
		void processWithdraw_FcyAccount_Success() {
			// given
			WithdrawRequest usdRequest = validRequest.toBuilder()
				.setCurrency("USD")
				.build();

			given(accountWithdrawService.processAccountWithdraw(
				eq(ACCOUNT_NUMBER), eq(CurrencyCode.USD), any(BigDecimal.class)))
				.willReturn(ACCOUNT_NUMBER);

			// when
			assertThatCode(() -> WithdrawService.processWithdraw(usdRequest, Withdraw_ID))
				.doesNotThrowAnyException();

			// then
			verify(accountWithdrawService).processAccountWithdraw(
				ACCOUNT_NUMBER, CurrencyCode.USD, new BigDecimal("1000.00"));
		}
	}

}
