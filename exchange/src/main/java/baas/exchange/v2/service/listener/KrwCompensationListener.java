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

    /**
     * “exchange-events” 토픽을 구독 → FCY_CREDIT_FAILED 또는 FCY_CREDIT_FAILED_PERMANENT 시 보상 수행
     */
    @KafkaListener(topics = "exchange-events",groupId = "exchange-consumer-group",
            containerFactory = "kafkaJsonListenerContainerFactory")
    public void onEvent(ExchangeEvent e) {
        if (e.getType() == EventType.FCY_CREDIT_FAILED || e.getType() == EventType.FCY_CREDIT_FAILED_PERMANENT) {
            // 1) 원화 계좌에 다시 크레딧(환불)
            krwAccountService.credit(e.getKrwAccount(), e.getAmount());

            // 2) 보상 완료 이벤트를 같은 토픽에 발행(CompensatableEventPublisher를 사용)
            compensatableEventPublisher.publish(
                    "exchange-events",
                    e.getSagaId(),
                    EventType.FCY_CREDIT_FAILED.name(),
                    e
            );
        }
    }
}
