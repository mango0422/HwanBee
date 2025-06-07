package baas.remittance.service.orchestration;

import baas.remittance.client.grpc.DepositGrpcClient;
import baas.remittance.client.grpc.WithdrawGrpcClient;
import baas.remittance.entity.RemittanceStatus;
import baas.remittance.service.event.RemittanceEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j @Component
@RequiredArgsConstructor
public class RemittanceFailureHandler {

    private final WithdrawGrpcClient withdrawGrpc;
    private final DepositGrpcClient depositGrpc;
    private final RemittanceStatusUpdater updater;

    @KafkaListener(
            topics = "remittance.status",
            groupId = "remit-compensate",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void on(RemittanceEvent e) {

        if (!RemittanceStatus.FAILED.name().equals(e.stepName())) return;

        updater.advance(e.sagaId(), e.clientTxId(), StepEvent.COMPENSATE_STARTED);
        log.info("[Failure][{}] compensation start", e.sagaId());

        Mono.when(
                        withdrawGrpc.compensate(e.sagaId(), e.fromAccount(), e.amount()),
                        depositGrpc.compensate(e.sagaId(), e.toAccount(), e.amount())
                )
                .publishOn(Schedulers.boundedElastic())
                .doOnSuccess(v -> {
                    updater.advance(e.sagaId(),e.clientTxId(), StepEvent.COMPENSATE_DONE);
                    log.info("[Failure][{}] compensation done", e.sagaId());
                })
                .doOnError(ex ->
                        log.error("[Failure][{}] compensation error: {}", e.sagaId(), ex.getMessage(), ex)
                )
                .subscribe();   // ✔ fire-and-forget (block 제거)
    }
}
