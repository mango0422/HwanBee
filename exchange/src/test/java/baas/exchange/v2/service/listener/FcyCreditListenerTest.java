//package baas.exchange.v2.service.listener;
//
//import baas.exchange.v2.domain.EventType;
//import baas.exchange.v2.dto.ExchangeEvent;
//import baas.exchange.v2.service.FcyAccountService;
//import baas.infra.core.EventPublisher;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.ArgumentCaptor;
//import org.mockito.Captor;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.beans.factory.annotation.Value;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.util.UUID;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class FcyCreditListenerTest {
//
//    @Mock
//    EventPublisher<ExchangeEvent> eventPublisher; // 이벤트 발행
//
//    @Mock
//    FcyAccountService fcyAccountService; // 외화 적립 서비스
//
//
//    @InjectMocks
//    FcyCreditListener fcyCreditListener; // 테스트 대상
//
//    @Captor
//    ArgumentCaptor<ExchangeEvent> exchangeEventArgumentCaptor; // 이벤트 캡쳐
//
//
//    @Test
//    void onEvent_success() {
//
//        // given - 사가 이벤트 입력
//        String exchangeId = UUID.randomUUID().toString();
//        BigDecimal krwAmount = BigDecimal.valueOf(1300);
//        ExchangeEvent event = new ExchangeEvent(
//                exchangeId,
//                EventType.KRW_DEBITED,
//                "krw123",
//                "fcy456",
//                krwAmount
//
//        );
//
//        BigDecimal fcyAmount = krwAmount.divide(BigDecimal.valueOf(3.5d), RoundingMode.HALF_UP);
//
//
//        // when
//        fcyCreditListener.onEvent(event);
//
//
//        // then
//        verify(fcyAccountService).credit("fcy456", krwAmount);
//        verify(eventPublisher).publish(eq("exchange-events"), exchangeEventArgumentCaptor.capture());
//
//        ExchangeEvent result = exchangeEventArgumentCaptor.getValue();
//
//        assertEquals(EventType.FCY_CREDITED, result.type());
//        assertEquals(fcyAmount, result.amount());
//
//
//    }
//
//    @Test
//    void onEvent_failure_Delayed() {
//        // given
//        String exchangeId = UUID.randomUUID().toString();
//        BigDecimal exampleAmount = BigDecimal.valueOf(1300);
//        ExchangeEvent event = new ExchangeEvent(
//                exchangeId,
//                EventType.KRW_DEBITED,
//                "krw123",
//                "fcy456",
//                exampleAmount
//        );
//
//        doThrow(new RuntimeException("timeout"))
//                .when(fcyAccountService).credit("fcy456", exampleAmount);
//
//        // when
//        fcyCreditListener.onEvent(event);
//
//        // then - 지연 큐로 재발행 검증
//        verify(eventPublisher).publish("exchange-events-delayed", event);
//
//        // then - 실패 이벤트는 아직 발행되지 않음
//        verify(eventPublisher, never()).publish(eq("exchange-events"), argThat(event1 -> event1.type() == EventType.FCY_CREDIT_FAILED));
//
//
//
//    }
//}