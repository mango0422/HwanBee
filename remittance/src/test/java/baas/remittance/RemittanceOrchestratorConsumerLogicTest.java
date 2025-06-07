package baas.remittance;

import baas.remittance.entity.RemittanceStatus;
import baas.remittance.service.RemittanceTxService;
import baas.remittance.service.orchestration.RemittanceStatusUpdater;
import baas.remittance.service.orchestration.StepEvent;
import org.junit.jupiter.api.*;
import org.mockito.*;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


@DisplayName("▶ RemittanceOrchestratorConsumer 논리 테스트")
class RemittanceOrchestratorConsumerLogicTest {

    @Mock
    private baas.remittance.client.grpc.WithdrawGrpcClient withdrawGrpc;

    @Mock
    private baas.remittance.client.grpc.DepositGrpcClient depositGrpc;

    @Mock
    private RemittanceTxService txService;

    @Mock
    private RemittanceStatusUpdater updater;

    @InjectMocks
    private baas.remittance.service.orchestration.RemittanceOrchestratorConsumer consumer;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    /*
    @Test
    @DisplayName("PENDING 이벤트 → 출금 호출 및 상태 전이")
    void testOn_Pending() {
        baas.remittance.service.event.RemittanceEvent event =
                new baas.remittance.service.event.RemittanceEvent(
                        "tx1", RemittanceStatus.PENDING.name(),
                        "111-111-111", "222-222-222", BigDecimal.ONE
                );
        when(withdrawGrpc.withdraw(anyString(), anyString(), any())).thenReturn(
                baas.grpc.account.withdrawal.WithdrawResponse.newBuilder().setSuccess(true).build()
        );
        // 호출
        consumer.on(event);
        // 상태 전이(advance)와 txService.markWithdrawProcessing, markWithdrawn 호출 검증
        verify(updater, times(1)).advance("tx1", StepEvent.WITHDRAW_REQUESTED);
        verify(txService, times(1)).markWithdrawProcessing("tx1");
        verify(withdrawGrpc, times(1)).withdraw("tx1", "111-111-111", BigDecimal.ONE);
        verify(txService, times(1)).markWithdrawn("tx1");
    }

    /*
    @Test
    @DisplayName("WITHDRAWN 이벤트 → 입금 호출 및 상태 전이")
    void testOn_Withdrawn() {
        baas.remittance.service.event.RemittanceEvent event =
                new baas.remittance.service.event.RemittanceEvent(
                        "tx1", RemittanceStatus.WITHDRAWN.name(),
                        "111-111-111", "222-222-222", BigDecimal.ONE
                    , "USD"
                );
        when(depositGrpc.deposit(anyString(), anyString(), any())).thenReturn(
                baas.grpc.account.deposit.DepositResponse.newBuilder().setSuccess(true).build()
        );
        consumer.on(event);
        verify(updater, times(1)).advance("tx1", StepEvent.DEPOSIT_REQUESTED);
        verify(txService, times(1)).markDepositProcessing("tx1");
        verify(depositGrpc, times(1)).deposit("tx1", "222-222-222", BigDecimal.ONE);
        verify(txService, times(1)).markDeposited("tx1");
    }

    @Test
    @DisplayName("DEPOSITED 이벤트 → SAGA_SUCCEEDED 상태 전이")
    void testOn_Deposited() {
        baas.remittance.service.event.RemittanceEvent event =
                new baas.remittance.service.event.RemittanceEvent(
                        "tx1", RemittanceStatus.DEPOSITED.name(),
                        "111-111-111", "222-222-222", BigDecimal.ONE
                );
        consumer.on(event);
        verify(updater, times(1)).advance("tx1", StepEvent.SAGA_SUCCEEDED);
    }

     */
}
