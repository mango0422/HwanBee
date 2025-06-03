package baas.exchange.v2.service;

import baas.accountdomain.entity.krw.KrwAccount;
import baas.accountdomain.repository.krw.KrwAccountRepository;
import baas.exchange.v2.exception.ExchangeErrorCode;
import baas.exchange.v2.exception.ExchangeErrorException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KrwAccountServiceTest {

    @Mock
    KrwAccountRepository krwAccountRepository;

    @Mock
    KrwAccount krwAccount;

    @InjectMocks
    KrwAccountService krwAccountService;

    @Captor
    ArgumentCaptor<KrwAccount> krwAccountArgumentCaptor;



    @Test
    void credit_success() {

        // given
        String accountId = "krw123";
        BigDecimal initialBalance = BigDecimal.valueOf(1_000);
        BigDecimal creditAmount = BigDecimal.valueOf(500);

        when(krwAccount.getBalance()).thenReturn(initialBalance);
        when(krwAccountRepository.findByAccountNumber(accountId)).thenReturn(Optional.of(krwAccount));

        // when
        krwAccountService.credit(accountId, creditAmount);

        // then
        verify(krwAccount).credit(initialBalance.add(creditAmount));
        verify(krwAccountRepository).save(krwAccountArgumentCaptor.capture());
        assertSame(krwAccount, krwAccountArgumentCaptor.getValue());
    }

    @Test
    void credit_failure_NotFoundAccount() {
        // given
        when(krwAccountRepository.findByAccountNumber("krw123"))
                .thenReturn(Optional.empty());


        // when
        ExchangeErrorException exception = assertThrows(ExchangeErrorException.class,
                () -> krwAccountService.credit("krw123", BigDecimal.ONE));

        assertEquals(ExchangeErrorCode.ACCOUNT_NOT_FOUND, exception.getErrorCode());
        verifyNoMoreInteractions(krwAccountRepository);

    }

    @Test
    void debit_success() {
        // given
        String accountId = "krw123";
        BigDecimal initialBalance = BigDecimal.valueOf(1_000);
        BigDecimal debitAmount = BigDecimal.valueOf(500);
        when(krwAccount.getBalance()).thenReturn(initialBalance);
        when(krwAccountRepository.findByAccountNumber(accountId)).thenReturn(Optional.of(krwAccount));

        // when
        krwAccountService.debit(accountId, debitAmount);


        // then
        verify(krwAccount).credit(initialBalance.subtract(debitAmount));

        // then
        verify(krwAccountRepository).save(krwAccountArgumentCaptor.capture());
        assertSame(krwAccount, krwAccountArgumentCaptor.getValue());


    }


    @Test
    void debit_failure_NotMinusBalance() {
        // given
        String accountId = "krw123";
        BigDecimal initialBalance = BigDecimal.valueOf(100);
        BigDecimal debitAmount = BigDecimal.valueOf(200);
        when(krwAccount.getBalance()).thenReturn(initialBalance);
        when(krwAccountRepository.findByAccountNumber(accountId)).thenReturn(Optional.of(krwAccount));


        // when
        ExchangeErrorException exception = assertThrows(
                ExchangeErrorException.class,
                () -> krwAccountService.debit(accountId, debitAmount)
        );

        // then
        assertEquals(ExchangeErrorCode.ACCOUNT_NOT_MINUS, exception.getErrorCode());
        verify(krwAccountRepository, never()).save(any());
    }

    @Test
    void debit_failure_NotFoundAccount() {
        // given
        when(krwAccountRepository.findByAccountNumber("krw123"))
                .thenReturn(Optional.empty());

        // when
        ExchangeErrorException exception = assertThrows(
                ExchangeErrorException.class,
                () -> krwAccountService.debit("krw123", BigDecimal.ONE)
        );

        // then
        assertEquals(ExchangeErrorCode.ACCOUNT_NOT_FOUND, exception.getErrorCode());
        verify(krwAccountRepository, never()).save(any());
    }
}