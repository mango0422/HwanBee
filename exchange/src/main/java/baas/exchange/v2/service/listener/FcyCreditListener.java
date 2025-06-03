package baas.exchange.v2.service.listener;

import baas.exchange.v2.domain.EventType;
import baas.exchange.v2.dto.ExchangeEvent;
import baas.exchange.v2.service.FcyAccountService;
import baas.infra.core.EventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@RequiredArgsConstructor
public class FcyCreditListener {

    private final FcyAccountService fcyAccountService;
    private final EventPublisher<ExchangeEvent> eventPublisher;
    @Value("${exchange.fx.rate}") private BigDecimal fxRate;

    @KafkaListener(topics = "exchange-events")
    public void onEvent(ExchangeEvent e){
        if (e.type() != EventType.KRW_DEBITED) return;

        try {
            BigDecimal fcyAmount = e.amount().divide(fxRate, RoundingMode.HALF_EVEN);

            fcyAccountService.credit(e.fcyAccount(), fcyAmount);

            eventPublisher.publish("exchange-events",new ExchangeEvent(e.sagaId(), EventType.FCY_CREDITED, e.krwAccount(), e.fcyAccount(), fcyAmount));

        } catch (Exception ex) {
            eventPublisher.publish("exchange-events", new ExchangeEvent(e.sagaId(), EventType.FCY_CREDIT_FAILED, e.krwAccount(), e.fcyAccount(), e.amount()));
        }
    }
}
