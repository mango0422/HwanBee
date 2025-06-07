package baas.remittance;

import baas.remittance.entity.RemittanceStatus;
import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.service.orchestration.RemittanceStatusUpdater;
import baas.remittance.service.orchestration.StepEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("▶ RemittanceStatusUpdater 테스트")
class RemittanceStatusUpdaterTest {

    @Mock
    private baas.remittance.repository.RemittanceTransactionRepository repo;

    @Mock
    private baas.infra.core.CacheManagerAdapter cacheAdapter;

    @InjectMocks
    private RemittanceStatusUpdater updater;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

//    @Test
//    @DisplayName("advance → 상태 전이 및 DB/Redis 업데이트")
//    void testAdvance_Normal() {
//        RemittanceTransaction tx = RemittanceTransaction.builder()
//                .transactionId("tx123")
//                .fromAccountNumber("111-111-111")
//                .toAccountNumber("222-222-222")
//                .amount(BigDecimal.TEN)
//                .currency(baas.remittance.entity.Currency.USD)
//                .description("desc")
//                .build();
//
//        // 모의: 기존 상태 PENDING
//        when(repo.findById("tx123")).thenReturn(Optional.of(tx));
//        // PENDING.next(WITHDRAW_REQUESTED) → WITHDRAWAL_PROCESSING
//        updater.advance("tx123", StepEvent.WITHDRAW_REQUESTED);
//        assertEquals(RemittanceStatus.WITHDRAWAL_PROCESSING, tx.getStatus());
//        verify(repo, times(1)).save(tx);
//        verify(cacheAdapter, times(1))
//                .put("orchestration:tx123", "WITHDRAWAL_PROCESSING", updater.props.getStatusCacheTtl().getSeconds());
//    }

    @Test
    @DisplayName("advance → 잘못된 이벤트 시 IllegalStateException 발생")
    void testAdvance_InvalidEvent() {
        RemittanceTransaction tx = RemittanceTransaction.builder()
                .transactionId("tx123")
                .clientTransactionId("Ctx123")
                .fromAccountNumber("111-111-111")
                .toAccountNumber("222-222-222")
                .amount(BigDecimal.ONE)
                .currency(baas.remittance.entity.Currency.KRW)
                .description("desc")
                .build();
        when(repo.findById("tx123")).thenReturn(Optional.of(tx));
        assertThrows(IllegalStateException.class,
                () -> updater.advance("tx123", "Ctx123", StepEvent.DEPOSIT_SUCCESS));
    }
}
