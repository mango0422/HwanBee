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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.deposit.entity.DepositStatus;
import baas.deposit.grpc.exception.ErrorMessages;
import baas.deposit.grpc.service.DepositRequestValidator;
import baas.deposit.repository.DepositRepository;
import baas.deposit.service.DepositService;
import baas.deposit.service.AccountDepositService;
import baas.grpc.account.deposit.DepositRequest;

@ExtendWith(MockitoExtension.class)
@DisplayName("DepositService 테스트")
class DepositServiceTest {

	@InjectMocks
	private DepositService depositService;

	@Mock
	private DepositRepository depositRepository;

	@Mock
	private AccountDepositService accountDepositService;


	private DepositRequest validRequest;
	private static final String DEPOSIT_ID = "DEP202405210001";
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
			.setRequestDatetime("2024-05-21 14:30:00")
			.build();
	}

	@Nested
	@DisplayName("정상 케이스")
	class SuccessCases {

		@Test
		@DisplayName("KRW 계좌 입금 성공")
		void processDeposit_KrwAccount_Success() {
			// given
			given(accountDepositService.processAccountDeposit(
				eq(ACCOUNT_NUMBER), eq(CurrencyCode.KRW), any(BigDecimal.class)))
				.willReturn(ACCOUNT_NUMBER);

			// when
			assertThatCode(() -> depositService.processDeposit(validRequest, DEPOSIT_ID))
				.doesNotThrowAnyException();

			// then
			verify(accountDepositService).processAccountDeposit(
				ACCOUNT_NUMBER, CurrencyCode.KRW, new BigDecimal("1000.00"));
			verify(depositRepository).save(argThat(deposit ->
				deposit.getDepositId().equals(DEPOSIT_ID) &&
					deposit.getStatus() == DepositStatus.SUCCESS
			));
		}

		@Test
		@DisplayName("FCY 계좌 입금 성공")
		void processDeposit_FcyAccount_Success() {
			// given
			DepositRequest usdRequest = validRequest.toBuilder()
				.setCurrency("USD")
				.build();

			given(accountDepositService.processAccountDeposit(
				eq(ACCOUNT_NUMBER), eq(CurrencyCode.USD), any(BigDecimal.class)))
				.willReturn(ACCOUNT_NUMBER);

			// when
			assertThatCode(() -> depositService.processDeposit(usdRequest, DEPOSIT_ID))
				.doesNotThrowAnyException();

			// then
			verify(accountDepositService).processAccountDeposit(
				ACCOUNT_NUMBER, CurrencyCode.USD, new BigDecimal("1000.00"));
		}
	}

}
