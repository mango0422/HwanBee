package baas.remittance.service.orchestration;

import baas.grpc.account.deposit.DepositResponse;
import baas.grpc.account.withdrawal.WithdrawResponse;
import baas.remittance.client.grpc.DepositGrpcClient;
import baas.remittance.client.grpc.WithdrawGrpcClient;
import baas.remittance.entity.RemittanceStatus;
import baas.remittance.global.exception.RemittanceException;
import baas.remittance.service.RemittanceTxService;
import baas.remittance.service.event.RemittanceEvent;
import io.grpc.StatusRuntimeException;
import io.netty.handler.timeout.TimeoutException;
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
                    updater.advance(e.sagaId(), e.clientTxId(), StepEvent.WITHDRAW_REQUESTED);

                    txService.markWithdrawProcessing(e.sagaId());
                    WithdrawResponse wr = withdrawGrpc.withdraw(e.sagaId(), e.fromAccount(), e.amount(), e.currency());

                    if (!wr.getSuccess()) throw new IllegalStateException("Withdraw failed");
                    txService.markWithdrawn(e.sagaId());   // 내부에서 WITHDRAWN 이벤트 발행
                }

                case WITHDRAWN -> {
                    updater.advance(e.sagaId(),e.clientTxId(), StepEvent.DEPOSIT_REQUESTED);

                    txService.markDepositProcessing(e.sagaId());
                    DepositResponse dr = depositGrpc.deposit(e.sagaId(), e.toAccount(), e.amount(), e.currency());

                    if (!dr.getSuccess()) throw new IllegalStateException("Deposit failed");
                    txService.markDeposited(e.sagaId());   // DEPOSITED 이벤트 발행
                }

                case DEPOSITED -> {
                    updater.advance(e.sagaId(), e.clientTxId(),StepEvent.SAGA_SUCCEEDED);
                    log.info("[Orchestrator][{}] Saga succeeded", e.sagaId());
                }
            }
        } catch (RemittanceException re) {
            // 도메인 레벨 오류(InsufficientBalance, DuplicateTransaction 등) → 즉시 실패 처리
            txService.markFailed(e.sagaId(), re.getMessage());
            return;
        } catch (StatusRuntimeException sre) {
            // gRPC DeadlineExceeded, UNAVAILABLE 등
            log.warn("[Orchestrator][{}] withdraw gRPC 일시 오류: {}", e.sagaId(), sre.getStatus());
            // 약간의 재시도(예: 1~2회), 아니면 후속 에러 처리 (DLT or 별도 큐)
            scheduleRetryWithdraw(e.sagaId());
            return;
        } catch (TimeoutException te) {
            // Reactor Mono.timeout 에서 발생
            log.warn("[Orchestrator][{}] withdraw 호출 타임아웃: {}", e.sagaId(), te.getMessage());
            scheduleRetryWithdraw(e.sagaId());
            return;
        } catch (Exception ex) {
            // 최후의 예외: 네트워크, DB 오류 등
            log.error("[Orchestrator][{}] withdraw 예외: {}", e.sagaId(), ex.getMessage(), ex);
            txService.markFailed(e.sagaId(), ex.getMessage());
            return;
        }
    }

    private void scheduleRetryWithdraw(String txId) {
        // 단순 예시: 1초 뒤에 다시 PENDING 상태 이벤트를 consumer로 보내도록,
        // 실제 운영 환경에서는 Dead Letter Queue나 백오프 정책을 사용한다.
        try {
            Thread.sleep(1000);
            // 동일한 PENDING 이벤트 재발행
            txService.markWithdrawProcessing(txId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
