package baas.exchange.v2.service.listener;

import baas.exchange.v2.config.ExchangeTopics;
import baas.exchange.v2.domain.EventType;
import baas.exchange.v2.dto.ExchangeEvent;
import baas.exchange.v2.service.FcyAccountService;
import baas.infra.core.EventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Slf4j
@Component
@RequiredArgsConstructor
public class FcyCreditListener {

    private static final int MAX_RETRY_COUNT = 3;
    private final FcyAccountService fcyAccountService;
    private final EventPublisher<ExchangeEvent> eventPublisher;

    @KafkaListener(
            topics           = ExchangeTopics.DEBITED,
            groupId          = "exchange-fcy-credit-group",
            containerFactory = "kafkaJsonListenerContainerFactory"
    )
    public void onEvent(ExchangeEvent e) {
        log.info("[FcyCreditListener] received {}", e);
        if (e.getType() != EventType.KRW_DEBITED) return;

        BigDecimal fcyAmt =
                e.getAmount().divide(e.getFxRate(), 8, RoundingMode.HALF_UP);

        try {
            fcyAccountService.credit(e.getFcyAccount(), fcyAmt);
            ExchangeEvent credEvt = new ExchangeEvent(
                    e.getSagaId(),
                    EventType.FCY_CREDITED,
                    e.getKrwAccount(),
                    e.getFcyAccount(),
                    fcyAmt,
                    0,
                    e.getFxRate()
            );
            eventPublisher.publish(ExchangeTopics.CREDITED, credEvt);

        } catch (Exception ex) {
            if (e.getRetryCount() < MAX_RETRY_COUNT) {
                ExchangeEvent retryEvt = new ExchangeEvent(
                        e.getSagaId(),
                        EventType.FCY_CREDIT_FAILED,
                        e.getKrwAccount(),
                        e.getFcyAccount(),
                        e.getAmount(),
                        e.getRetryCount() + 1,
                        e.getFxRate()
                );
                eventPublisher.publish(ExchangeTopics.RETRY, retryEvt);
            } else {
                ExchangeEvent failEvt = new ExchangeEvent(
                        e.getSagaId(),
                        EventType.FCY_CREDIT_FAILED_PERMANENT,
                        e.getKrwAccount(),
                        e.getFcyAccount(),
                        e.getAmount(),
                        e.getRetryCount(),
                        e.getFxRate()
                );
                eventPublisher.publish(ExchangeTopics.FAILED, failEvt);
            }
        }
    }
}
