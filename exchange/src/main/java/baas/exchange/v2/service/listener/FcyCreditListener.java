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

    private static final int MAX_RETRY_COUNT = 3;

    private final FcyAccountService fcyAccountService;
    private final EventPublisher<ExchangeEvent> eventPublisher;

    @KafkaListener(topics = "exchange-events")
    public void onEvent(ExchangeEvent e){
        if (e.type() == EventType.KRW_DEBITED) {
            handleFcyCredit(e);
        } else if (e.type() == EventType.FCY_CREDIT_FAILED) {
            retryFcyCredit(e);


        }


    }

    private void handleFcyCredit(ExchangeEvent e){
        String sagaId = e.sagaId();
        String krwAccount = e.krwAccount();
        String fcyAccount = e.fcyAccount();
        BigDecimal krwAmount = e.amount();
        BigDecimal fxRate = e.amount();
        int retryCount = 0;

        try {
            BigDecimal fcyAmount = krwAmount.divide(fxRate, 8, RoundingMode.HALF_UP);

            fcyAccountService.credit(fcyAccount, fcyAmount);

            ExchangeEvent successEvent = new ExchangeEvent(
                    sagaId,
                    EventType.FCY_CREDITED,
                    krwAccount,
                    fcyAccount,
                    fcyAmount,
                    0,
                    fxRate
            );

            eventPublisher.publish("exchange-events", successEvent);

        } catch (Exception ex) {
            if (retryCount < MAX_RETRY_COUNT) {
                ExchangeEvent retryEvent = new ExchangeEvent(
                        sagaId,
                        EventType.FCY_CREDIT_FAILED,
                        krwAccount,
                        fcyAccount,
                        krwAmount,
                        retryCount + 1,
                        fxRate
                );
                eventPublisher.publish("exchange-events-delayed", retryEvent);
            } else {
                ExchangeEvent permanentFailureEvent = new ExchangeEvent(
                        sagaId,
                        EventType.FCY_CREDIT_FAILED_PERMANENT,
                        krwAccount,
                        fcyAccount,
                        krwAmount,
                        retryCount,
                        fxRate
                );
                eventPublisher.publish("exchange-events", permanentFailureEvent);
            }
        }
    }

    private void retryFcyCredit(ExchangeEvent e){
        handleFcyCredit(e);
    }
}
