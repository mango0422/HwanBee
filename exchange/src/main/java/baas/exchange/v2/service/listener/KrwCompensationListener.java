package baas.exchange.v2.service.listener;

import baas.exchange.v2.config.ExchangeTopics;
import baas.exchange.v2.domain.EventType;
import baas.exchange.v2.domain.ExchangeStateLog;
import baas.exchange.v2.dto.ExchangeEvent;
import baas.exchange.v2.service.KrwAccountService;
import baas.infra.core.CompensatableEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


@Component
@RequiredArgsConstructor
public class KrwCompensationListener {

    private final KrwAccountService krwAccountService;
    private final CompensatableEventPublisher<ExchangeEvent> compensatableEventPublisher;

    @Transactional("kafkaTransactionManager")
    @KafkaListener(
            topics = ExchangeTopics.FAILED,
            groupId = "exchange-krw-compensation-group",
            containerFactory = "kafkaJsonListenerContainerFactory"
    )
    public void onEvent(ExchangeEvent e) {
        if (e.getType() == EventType.FCY_CREDIT_FAILED
                || e.getType() == EventType.FCY_CREDIT_FAILED_PERMANENT) {

            krwAccountService.credit(e.getKrwAccount(), e.getAmount());

            compensatableEventPublisher.publish(
                    ExchangeTopics.COMPENSATED,
                    e.getSagaId(),
                    EventType.FCY_CREDIT_FAILED.name(),
                    e
            );
        }
    }
}
