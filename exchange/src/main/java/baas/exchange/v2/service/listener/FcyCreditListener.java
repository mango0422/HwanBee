package baas.exchange.v2.service.listener;

import baas.exchange.v2.domain.EventType;
import baas.exchange.v2.dto.ExchangeEvent;
import baas.exchange.v2.service.FcyAccountService;
import baas.infra.core.EventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


import java.math.BigDecimal;
import java.math.RoundingMode;

@Slf4j
@Component
@RequiredArgsConstructor
public class FcyCreditListener {

    private static final int MAX_RETRY_COUNT = 3;

    private final FcyAccountService fcyAccountService;       // 실제 외화 적립 로직
    private final EventPublisher<ExchangeEvent> eventPublisher;

    /**
     * 1) EventType.KRW_DEBITED → 외화 적립 시도
     *    - 성공 → "exchange-events" 토픽에 EventType.FCY_CREDITED 발행
     *    - 예외 → retryCount < MAX → "exchange-events-delayed" 토픽에 EventType.FCY_CREDIT_FAILED(retryCount+1)
     *              retryCount >= MAX → "exchange-events" 토픽에 EventType.FCY_CREDIT_FAILED_PERMANENT 발행
     */
    @KafkaListener(topics = "exchange-events", groupId = "exchange-consumer-group",
            containerFactory = "kafkaJsonListenerContainerFactory")
    public void onEvent(ExchangeEvent e) {
        // 1) 리스너에 진입했는지 확인
        log.info("[FcyCreditListener] received event → sagaId={}, type={}, krwAccount={}, fcyAccount={}, amount={}, retryCount={}, fxRate={}",
                e.getSagaId(), e.getType(), e.getKrwAccount(), e.getFcyAccount(), e.getAmount(), e.getRetryCount(), e.getFxRate());

        if (e.getType() != EventType.KRW_DEBITED) {
            return;
        }

        String sagaId     = e.getSagaId();
        String fcyAccount = e.getFcyAccount();
        BigDecimal krwAmt = e.getAmount();
        BigDecimal fxRate = e.getFxRate();
        int retryCount    = e.getRetryCount();

        try {
            // 1. 원화 금액 → 외화 금액 계산
            BigDecimal fcyAmount = krwAmt.divide(fxRate, 8, RoundingMode.HALF_UP);
            log.info("[FcyCreditListener] calculated fcyAmount = {}", fcyAmount);

            // 2. 외화 계좌에 적립
            fcyAccountService.credit(fcyAccount, fcyAmount);
            log.info("[FcyCreditListener] fcyAccountService.credit 호출 성공: account={}, amount={}", fcyAccount, fcyAmount);

            // 3. 성공 이벤트 발행
            ExchangeEvent creditedEvent = new ExchangeEvent(
                    sagaId,
                    EventType.FCY_CREDITED,
                    e.getKrwAccount(),
                    fcyAccount,
                    fcyAmount,
                    0,          // 성공이므로 retryCount=0
                    fxRate
            );
            eventPublisher.publish("exchange-events", creditedEvent);
            log.info("[FcyCreditListener] FCY_CREDITED 이벤트 발행 → sagaId={}, amount={}", sagaId, fcyAmount);

        } catch (Exception ex) {
            log.error("[FcyCreditListener] 외화 적립 중 예외 발생: {}", ex.getMessage(), ex);
            // 4. 실패 시
            if (retryCount < MAX_RETRY_COUNT) {
                ExchangeEvent retryEvt = new ExchangeEvent(
                        sagaId,
                        EventType.FCY_CREDIT_FAILED,
                        e.getKrwAccount(),
                        fcyAccount,
                        krwAmt,
                        retryCount + 1,
                        fxRate
                );
                eventPublisher.publish("exchange-events-delayed", retryEvt);
                log.info("[FcyCreditListener] 재시도 이벤트 발행: retryCount={}", retryCount + 1);
            } else {
                ExchangeEvent permFailEvt = new ExchangeEvent(
                        sagaId,
                        EventType.FCY_CREDIT_FAILED_PERMANENT,
                        e.getKrwAccount(),
                        fcyAccount,
                        krwAmt,
                        retryCount,
                        fxRate
                );
                eventPublisher.publish("exchange-events", permFailEvt);
                log.info("[FcyCreditListener] 영구 실패 이벤트 발행 (retryCount>=MAX): retryCount={}", retryCount);
            }
        }
    }
}