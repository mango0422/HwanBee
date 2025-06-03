package baas.remittance.service.orchestration;

import baas.grpc.account.deposit.DepositResponse;
import baas.grpc.account.withdrawal.WithdrawResponse;
import baas.remittance.client.grpc.DepositGrpcClient;
import baas.remittance.client.grpc.WithdrawGrpcClient;
import baas.remittance.entity.RemittanceStatus;
import baas.remittance.service.RemittanceTxService;
import baas.remittance.service.event.RemittanceEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RemittanceOrchestratorConsumer {

    private final WithdrawGrpcClient withdrawGrpc;
    private final DepositGrpcClient  depositGrpc;
    private final RemittanceTxService txService;
    private final RemittanceStatusUpdater updater;

    @KafkaListener(
            topics = "remittance.status",
            groupId = "remit-orchestrator",
            containerFactory = "kafkaListenerContainerFactory" // 트랜잭션 리스너 설정 확인
    )
    public void on(RemittanceEvent e) {

        try {
            switch (RemittanceStatus.valueOf(e.stepName())) {

                case PENDING -> {
                    updater.advance(e.sagaId(), StepEvent.WITHDRAW_REQUESTED);

                    // ★ 동기 RPC 호출
                    WithdrawResponse wr = withdrawGrpc.withdraw(e.sagaId(), e.fromAccount(), e.amount());

                    if (!wr.getSuccess()) throw new IllegalStateException("Withdraw failed");
                    txService.markWithdrawn(e.sagaId());   // 내부에서 WITHDRAWN 이벤트 발행
                }

                case WITHDRAWN -> {
                    updater.advance(e.sagaId(), StepEvent.DEPOSIT_REQUESTED);

                    DepositResponse dr = depositGrpc.deposit(e.sagaId(), e.toAccount(), e.amount());

                    if (!dr.getSuccess()) throw new IllegalStateException("Deposit failed");
                    txService.markDeposited(e.sagaId());   // DEPOSITED 이벤트 발행
                }

                case DEPOSITED -> {
                    updater.advance(e.sagaId(), StepEvent.SAGA_SUCCEEDED);
                    log.info("[Orchestrator][{}] Saga succeeded", e.sagaId());
                }
            }
        } catch (Exception ex) {          // RPC 실패 · 런타임 오류
            log.error("[Orchestrator][{}] error: {}", e.sagaId(), ex.getMessage());
            txService.markFailed(e.sagaId(), ex.getMessage());   // FAILED 이벤트 발행
            throw ex;   // 리스너에게 예외 전달 → Kafka 재시도 or DLT
        }
    }
}
