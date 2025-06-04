package baas.remittance;

import baas.remittance.global.exception.RemittanceException;
import baas.remittance.service.RemittanceTxService;
import baas.remittance.service.cache.RemittanceCache;
import baas.remittance.service.command.RemittanceCommand;
import baas.remittance.service.orchestration.RemittanceStatusUpdater;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("▶ RemittanceTxService 멱등성 테스트")
class RemittanceTxServiceIdempotencyTest {

    @Mock
    private RemittanceCache remittanceCache;

    @Mock
    private baas.remittance.repository.RemittanceTransactionRepository repo;

    @Mock
    private baas.infra.core.EventPublisher<baas.remittance.service.event.RemittanceEvent> publisher;

    @Mock
    private RemittanceStatusUpdater statusUpdater;

    @InjectMocks
    private RemittanceTxService txService;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("existsTx=true 시 DuplicateTransactionException 발생")
    void testIdempotency() {
        RemittanceCommand cmd = new RemittanceCommand(
                "tx1", "111-111-111", "222-222-222", BigDecimal.ONE, "USD", "desc"
        );
        when(remittanceCache.existsTx("tx1")).thenReturn(true);
        assertThrows(RemittanceException.DuplicateTransactionException.class, () -> txService.remit(cmd));
    }
}