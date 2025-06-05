package baas.exchange.v2.service.listener;

import baas.exchange.v2.domain.EventType;
import baas.exchange.v2.domain.ExchangeStateLog;
import baas.exchange.v2.dto.ExchangeEvent;
import baas.exchange.v2.service.KrwAccountService;
import baas.infra.core.CompensatableEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KrwCompensationListener {

    private final CompensatableEventPublisher<ExchangeEvent> compensatableEventPublisher;
    private final KrwAccountService krwAccountService;


    @KafkaListener(topics = "exchange-events")
    public void onEvent(ExchangeEvent e) {
        if (e.type() == EventType.FCY_CREDIT_FAILED || e.type() == EventType.FCY_CREDIT_FAILED_PERMANENT) {
            krwAccountService.credit(e.krwAccount(), e.amount());

            compensatableEventPublisher.publish("exchange-events", e.sagaId(), EventType.FCY_CREDIT_FAILED.name(), e);
        }
    }
}
