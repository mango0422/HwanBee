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

    private final ExchangeRequestSnapshotRepository exchangeRequestSnapshotRepository;
    private final EventPublisher<ExchangeEvent> eventPublisher;

    @Scheduled(fixedDelay = 600000)
    public void retryFailed() {
        exchangeRequestSnapshotRepository.findByStatus(ExchangeType.PENDING).forEach(req -> {
            eventPublisher.publish("exchange-events", new ExchangeEvent(
                    req.getExchangeId(), EventType.KRW_DEBITED, req.getKrwAccount(), req.getFcyAccount(), req.getKrwAmount(),0,req.getFxRate()
            ));
        });
    }
}
