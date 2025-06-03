package baas.exchange.v2.service;

import baas.accountdomain.entity.fcy.FcyAccount;
import baas.accountdomain.repository.fcy.FcyAccountRepository;
import baas.exchange.v2.exception.ExchangeErrorCode;
import baas.exchange.v2.exception.ExchangeErrorException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FcyAccountServiceTest {

    @Mock
    FcyAccount fcyAccount;

    @Mock
    FcyAccountRepository fcyAccountRepository;

    @InjectMocks
    FcyAccountService fcyAccountService;

    @Captor
    ArgumentCaptor<FcyAccount> fcyAccountArgumentCaptor;

    @Test
    void credit_success() {

        // given
        String accountId = "fcy456";
        BigDecimal initialBalance = BigDecimal.valueOf(1_000);
        BigDecimal creditAmount = BigDecimal.valueOf(500);

        when(fcyAccount.getBalance()).thenReturn(initialBalance);
        when(fcyAccountRepository.findByAccountNumber(accountId)).thenReturn(Optional.of(fcyAccount));

        // when
        fcyAccountService.credit(accountId, creditAmount);

        // then
        verify(fcyAccount).credit(initialBalance.add(creditAmount));
        verify(fcyAccountRepository).save(fcyAccountArgumentCaptor.capture());
        assertSame(fcyAccount, fcyAccountArgumentCaptor.getValue());



    }

    @Test
    void credit_failure_NotFoundAccount() {

        // given
        when(fcyAccountRepository.findByAccountNumber("fcy456"))
                .thenReturn(Optional.empty());


        // when
        ExchangeErrorException exception = assertThrows(
                ExchangeErrorException.class,
                () -> fcyAccountService.credit("fcy456", BigDecimal.valueOf(500))

        );

        // then
        assertEquals(ExchangeErrorCode.ACCOUNT_NOT_FOUND, exception.getErrorCode());
        verifyNoMoreInteractions(fcyAccountRepository);

    }
}