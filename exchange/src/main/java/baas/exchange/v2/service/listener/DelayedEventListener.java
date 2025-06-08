package baas.exchange.v2.service.listener;

import baas.exchange.v2.config.ExchangeTopics;
import baas.exchange.v2.dto.ExchangeEvent;
import baas.infra.core.EventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DelayedEventListener {

    private final EventPublisher<ExchangeEvent> eventPublisher;

    @KafkaListener(
            topics           = ExchangeTopics.RETRY,
            groupId          = "exchange-retry-consumer-group",
            containerFactory = "kafkaJsonListenerContainerFactory"
    )
    public void onDelayed(ExchangeEvent e) {
        eventPublisher.publish(ExchangeTopics.DEBITED, e);
    }
}
