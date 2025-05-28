// Example structure for RemittanceOrchestratorConsumer
package baas.remittance.service.orchestration;

import baas.remittance.client.grpc.DepositGrpcClient;
import baas.remittance.client.grpc.WithdrawGrpcClient;
import baas.remittance.entity.RemittanceStatus;
import baas.remittance.service.RemittanceTxService; // or RemittanceStatusUpdater
import baas.remittance.service.event.RemittanceEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class RemittanceOrchestratorConsumer {
    private final WithdrawGrpcClient withdrawGrpcClient;
    private final DepositGrpcClient depositGrpcClient;
    private final RemittanceTxService remittanceTxService; // Manages transaction state updates
    // Or more granularly:
    // private final RemittanceStatusUpdater statusUpdater;


    // Example: Consuming from a general status topic
    @KafkaListener(topics = "remittance.status", groupId = "remittance-orchestrator")
    public void handleRemittanceStatusEvent(RemittanceEvent event) {
        log.info("Received remittance event: SagaID={}, Step={}, Amount={}", event.sagaId(), event.stepName(), event.amount());

        try {
            switch (RemittanceStatus.valueOf(event.stepName())) {
                case PENDING:
                    // Initial state, trigger withdrawal
                    log.info("PENDING: Initiating withdrawal for txId: {}", event.sagaId());
                    // This would typically be done by the API layer initiating the saga.
                    // If orchestrator needs to kick it off from PENDING:
                    // withdrawGrpcClient.withdraw(event.sagaId(), event.sourceAccount(), event.amount());
                    // Then, the callback from withdrawal would publish a WITHDRAWN event.
                    break;

                case WITHDRAWN:
                    // Withdrawal was successful, now trigger deposit
                    log.info("WITHDRAWN: Initiating deposit for txId: {}", event.sagaId());
                    depositGrpcClient.deposit(event.sagaId(), event.targetAccount(), event.amount());
                    // The callback from deposit (if it's also async via Kafka) would publish DEPOSITED.
                    // Or, if gRPC is synchronous, update status directly.
                    // remittanceTxService.markDeposited(event.sagaId(), event.amount()); // If deposit gRPC is sync
                    break;

                case DEPOSITED:
                    // Deposit was successful, remittance is complete (or further steps)
                    log.info("DEPOSITED: Remittance successful for txId: {}", event.sagaId());
                    // Potentially publish a REMITTANCE_SUCCESS event or mark transaction as SUCCESS
                    // remittanceTxService.markSuccess(event.sagaId()); // Assuming a method like this
                    break;

                case FAILED:
                    log.error("FAILED: Remittance failed for txId: {}. Reason might be in another event or DB.", event.sagaId());
                    // Initiate compensation if necessary, or just log.
                    // The markFailed in RemittanceTxService already publishes a FAILED event.
                    break;

                default:
                    log.warn("Unhandled event step: {}", event.stepName());
            }
        } catch (Exception e) {
            log.error("Error processing remittance event for txId {}: {}", event.sagaId(), e.getMessage(), e);
            // The DefaultErrorHandler in KafkaConsumerConfig will handle retries/DLT.
            // If specific business exception needs to trigger a specific compensation immediately:
            // remittanceTxService.markFailed(event.sagaId(), "Orchestration error: " + e.getMessage());
            throw e; // Re-throw to let the infra error handler manage it.
        }
    }
}