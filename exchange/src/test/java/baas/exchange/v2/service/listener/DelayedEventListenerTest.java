//package baas.exchange.v2.service.listener;
//
//import baas.exchange.v2.domain.EventType;
//import baas.exchange.v2.dto.ExchangeEvent;
//import baas.infra.core.EventPublisher;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.math.BigDecimal;
//import java.util.UUID;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.verify;
//
//@ExtendWith(MockitoExtension.class)
//class DelayedEventListenerTest {
//
//    @Mock
//    EventPublisher<ExchangeEvent> eventPublisher;
//
//    @InjectMocks
//    DelayedEventListener delayedEventListener;
//
//    @Test
//    void onDelayed_rePushlishesToMainTopic() {
//
//        // given - 지연 큐 예시 메시지
//        ExchangeEvent event = new ExchangeEvent(UUID.randomUUID().toString(), EventType.KRW_DEBITED, "krw123", "fcy456", BigDecimal.valueOf(1300));
//
//        // when - 지연 리스너 호출
//        delayedEventListener.onDelayed(event);
//
//        // then - 원래 토픽으로 재발행되는지 확인
//        verify(eventPublisher).publish("exchange-events",event);
//
//
//    }
//
//
//}