package baas.remittance;

import baas.remittance.entity.RemittanceStatus;
import baas.remittance.service.orchestration.RemittanceStatusUpdater;
import baas.remittance.service.orchestration.StepEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Duration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@DisplayName("▶ RemittanceFailureHandler 논리 테스트")
class RemittanceFailureHandlerLogicTest {

    @Mock
    private baas.remittance.client.grpc.WithdrawGrpcClient withdrawGrpc;

    @Mock
    private baas.remittance.client.grpc.DepositGrpcClient depositGrpc;

    @Mock
    private RemittanceStatusUpdater updater;

    @InjectMocks
    private baas.remittance.service.orchestration.RemittanceFailureHandler handler;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }
/*
    @Test
    @DisplayName("FAILED 이벤트 → 보상 호출 및 상태 전이")
    void testOn_Failed() {
        baas.remittance.service.event.RemittanceEvent event =
                new baas.remittance.service.event.RemittanceEvent(
                        "tx1", "Ctx1",RemittanceStatus.FAILED.name(),
                        "111-111-111", "222-222-222", BigDecimal.ONE,
                        "KRW"
                );
        // compensate 메서드가 Mono 완료를 반환
        when(withdrawGrpc.compensate(anyString(), anyString(), any()))
                .thenReturn(Mono.just(baas.grpc.account.withdrawal.CompensateWithdrawResponse.newBuilder()
                        .setSuccess(true).build()));
        when(depositGrpc.compensate(anyString(), anyString(), any()))
                .thenReturn(Mono.just(baas.grpc.account.deposit.CompensateDepositResponse.newBuilder()
                        .setSuccess(true).build()));

        handler.on(event);

        // Mono.when() 구독 시 비동기로 처리되므로 잠시 기다림
        StepVerifier.create(Mono.delay(Duration.ofMillis(200))).verifyComplete();

        InOrder inOrder = inOrder(updater);
        inOrder.verify(updater).advance("tx1", "Ctx1",StepEvent.COMPENSATE_STARTED);
        inOrder.verify(updater).advance("tx1", "Ctx1",StepEvent.COMPENSATE_DONE);
        verify(withdrawGrpc, times(1)).compensate("tx1", "111-111-111", BigDecimal.ONE);
        verify(depositGrpc, times(1)).compensate("tx1", "222-222-222", BigDecimal.ONE);
    }

 */
}
