// src/test/java/baas/remittance/service/RemittanceServiceTest.java
package baas.remittance.service;

import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.repository.RemittanceTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RemittanceServiceTest {

    @InjectMocks
    private RemittanceService remittanceService;

    @Mock
    private RemittanceTransactionRepository repository;

    private final String TX_ID = "tx-123";

    @Test
    void createTransaction_shouldSaveAndReturnEntity() {
        // given
        RemittanceTransaction tx = RemittanceTransaction.builder()
                .transactionId(TX_ID)
                .fromAccountNumber("A001")
                .toAccountNumber("B002")
                .amount(1000L)
                .currency("KRW")
                .description("테스트")
                .authType("SMS")
                .authVerified(true)
                .build();

        when(repository.save(any(RemittanceTransaction.class))).thenReturn(tx);

        // when
        RemittanceTransaction result = remittanceService.createTransaction(
                new baas.remittance.dto.RemittanceRequestDto(
                        TX_ID, "A001", "B002", 1000L,
                        "KRW", "테스트", "SMS", true
                )
        );

        // then
        assertThat(result.getTransactionId()).isEqualTo(TX_ID);
        assertThat(result.getStatus()).isEqualTo(baas.remittance.entity.RemittanceStatus.PENDING);
        verify(repository, times(1)).save(any());
    }

    @Test
    void updateWithdrawalInfo_shouldUpdateStatusToWithdrawn() {
        // given
        RemittanceTransaction tx = RemittanceTransaction.builder()
                .transactionId(TX_ID).build();
        when(repository.findById(TX_ID)).thenReturn(Optional.of(tx));

        // when
        remittanceService.updateWithdrawalInfo(TX_ID, "w-001");

        // then
        assertThat(tx.getWithdrawalId()).isEqualTo("w-001");
        assertThat(tx.getStatus()).isEqualTo(baas.remittance.entity.RemittanceStatus.WITHDRAWN);
    }

    @Test
    void updateDepositInfo_shouldUpdateStatusToDeposited() {
        RemittanceTransaction tx = RemittanceTransaction.builder()
                .transactionId(TX_ID).build();
        when(repository.findById(TX_ID)).thenReturn(Optional.of(tx));

        remittanceService.updateDepositInfo(TX_ID, "d-001");

        assertThat(tx.getDepositId()).isEqualTo("d-001");
        assertThat(tx.getStatus()).isEqualTo(baas.remittance.entity.RemittanceStatus.DEPOSITED);
    }

    @Test
    void markAsFailed_shouldSetStatusFailedAndMessage() {
        RemittanceTransaction tx = RemittanceTransaction.builder()
                .transactionId(TX_ID).build();
        when(repository.findById(TX_ID)).thenReturn(Optional.of(tx));

        remittanceService.markAsFailed(TX_ID, "오류");

        assertThat(tx.getStatus()).isEqualTo(baas.remittance.entity.RemittanceStatus.FAILED);
        assertThat(tx.getErrorMessage()).isEqualTo("오류");
    }
}
