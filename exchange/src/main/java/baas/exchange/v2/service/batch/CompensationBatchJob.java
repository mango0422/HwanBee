package baas.exchange.v2.service.batch;


import baas.exchange.v2.domain.EventType;
import baas.exchange.v2.domain.ExchangeType;
import baas.exchange.v2.dto.ExchangeEvent;
import baas.exchange.v2.repository.ExchangeRequestSnapshotRepository;
import baas.infra.core.EventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CompensationBatchJob {

    private final ExchangeRequestSnapshotRepository snapshotRepo;
    private final EventPublisher<ExchangeEvent> eventPublisher;

    /**
     * 매 10분마다 PENDING 상태인 스냅샷을 조회하여 재시도 메시지를 발행
     */
    @Scheduled(fixedDelay = 600_000)
    public void retryFailed() {
        snapshotRepo.findByStatus(ExchangeType.PENDING).forEach(req -> {
            ExchangeEvent retryEvent = new ExchangeEvent(
                    req.getExchangeId(),
                    EventType.KRW_DEBITED,
                    req.getKrwAccount(),
                    req.getFcyAccount(),
                    req.getKrwAmount(),
                    0,
                    req.getFxRate()
            );
            eventPublisher.publish("exchange-events", retryEvent);
        });
    }
}
