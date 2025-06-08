//package baas.exchange.v2.service.listener;
//
//import baas.exchange.v2.domain.EventType;
//import baas.exchange.v2.dto.ExchangeEvent;
//import baas.exchange.v2.service.KrwAccountService;
//import baas.infra.core.CompensatableEventPublisher;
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
//import static org.mockito.Mockito.verifyNoInteractions;
//
//@ExtendWith(MockitoExtension.class)
//class KrwCompensationListenerTest {
//
//    @Mock
//    CompensatableEventPublisher<ExchangeEvent> compensatableEventPublisher;
//
//    @Mock
//    KrwAccountService krwAccountService;
//
//    @InjectMocks
//    KrwCompensationListener krwCompensationListener;
//
//    @Test
//    void onEvent_fcyCreditFailed_triggersCompensation() {
//
//        // given - FCY_CREDIT_FAILED 이벤트
//        String exchangeId = UUID.randomUUID().toString();
//        ExchangeEvent event = new ExchangeEvent(
//                exchangeId,
//                EventType.KRW_CREDIT_FAILED,
//                "krw123",
//                "fcy456",
//                BigDecimal.valueOf(1300)
//        );
//
//
//        // when - 이벤트 처리 호출
//        krwCompensationListener.onEvent(event);
//
//        // then - 원화 환불 서비스 호출 검증
//        verify(krwAccountService).credit("krw123", BigDecimal.valueOf(1300));
//
//        // then - 보상 트랜젝션 이벤트 발행 검증
//        verify(compensatableEventPublisher).publish(
//                "exchange-events",
//                event.sagaId(),
//                EventType.FCY_CREDIT_FAILED.name(),
//                event
//        );
//    }
//
//    @Test
//    void onEvent_otherEvent_noAction(){
//
//        //given - FCY_CREDITED 성공 이벤트
//        String exchangeId = UUID.randomUUID().toString();
//
//        ExchangeEvent event = new ExchangeEvent(
//            exchangeId, EventType.FCY_CREDITED, "krw123", "fcy456", BigDecimal.valueOf(1300)
//        );
//
//        // when - 이벤트 처리 호출
//        krwCompensationListener.onEvent(event);
//
//        // then - 원화 환불이나 보상 이벤트 발행이 전혀 없어야 됌
//        verifyNoInteractions(krwAccountService, compensatableEventPublisher);
//
//
//    }
//}