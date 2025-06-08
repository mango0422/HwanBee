//package baas.exchange.v2.service;
//
//import baas.exchange.v2.domain.EventType;
//import baas.exchange.v2.domain.ExchangeRequestSnapshot;
//import baas.exchange.v2.domain.ExchangeStateLog;
//import baas.exchange.v2.domain.ExchangeType;
//import baas.exchange.v2.dto.ExchangeEvent;
//import baas.exchange.v2.dto.request.ExchangeReqDto;
//import baas.exchange.v2.repository.ExchangeRequestSnapshotRepository;
//import baas.exchange.v2.repository.ExchangeStateLogRepository;
//import baas.infra.core.EventPublisher;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.ArgumentCaptor;
//import org.mockito.Captor;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//
//import java.math.BigDecimal;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class ExchangeOrchestrationServiceTest {
//
//    @Mock
//    EventPublisher<ExchangeEvent> eventPublisher;
//
//    @Mock
//    ExchangeRequestSnapshotRepository exchangeRequestSnapshotRepository;
//
//    @Mock
//    ExchangeStateLogRepository exchangeStateLogRepository;
//
//    @Mock
//    KrwAccountService krwAccountService;
//
//    @InjectMocks
//    ExchangeOrchestrationService exchangeOrchestrationService;
//
//    @Captor
//    ArgumentCaptor<ExchangeEvent> exchangeEventArgumentCaptor;
//
//    @Captor
//    ArgumentCaptor<ExchangeRequestSnapshot> exchangeRequestSnapshotArgumentCaptor;
//
//    @Captor
//    ArgumentCaptor<ExchangeStateLog> exchangeStateLogArgumentCaptor;
//
//
//    @Test
//    void startKrwToFcySaga_success() {
//
//        //given
//        ExchangeReqDto exchangeReqDto = new ExchangeReqDto("krw123", "fcy456", BigDecimal.valueOf(1300));
//
//        // when
//        exchangeOrchestrationService.startKrwToFcySaga(exchangeReqDto);
//
//        // then - 스냅샷 저장 검증
//        verify(exchangeRequestSnapshotRepository).save(exchangeRequestSnapshotArgumentCaptor.capture());
//        ExchangeRequestSnapshot exchangeRequestSnapshot = exchangeRequestSnapshotArgumentCaptor.getValue();
//        assertEquals("krw123", exchangeRequestSnapshot.getKrwAccount());
//        assertEquals(ExchangeType.PENDING, exchangeRequestSnapshot.getStatus());
//
//        // then - 상태 로그 저장 검증 - 출금 시작, 출금 완료 두번씩
//        verify(exchangeStateLogRepository, times(2)).save(exchangeStateLogArgumentCaptor.capture());
//        assertEquals(EventType.KRW_DEBITED, exchangeStateLogArgumentCaptor.getAllValues().get(0).getState());
//        assertEquals(EventType.KRW_DEBITED_FINISHED, exchangeStateLogArgumentCaptor.getAllValues().get(1).getState());
//
//        // then - 원화 차감 서비스 호출
//        verify(krwAccountService).debit("krw123", BigDecimal.valueOf(1300));
//
//        // then - 이벤트 발행 검증
//        verify(eventPublisher).publish(eq("exchange-events"), exchangeEventArgumentCaptor.capture());
//        ExchangeEvent exchangeEvent = exchangeEventArgumentCaptor.getValue();
//        assertEquals(EventType.KRW_DEBITED, exchangeEvent.type());
//        assertEquals(BigDecimal.valueOf(1300), exchangeEvent.amount());
//    }
//
//
//    @Test
//    void startKrwToFcySaga_failure() {
//
//        //given - 원화 차감 시 예외 발생
//        ExchangeReqDto exchangeRequest = new ExchangeReqDto("krw123", "fcy456", BigDecimal.valueOf(1300));
//        doThrow(new RuntimeException("DB down"))
//                .when(krwAccountService).debit("krw123", BigDecimal.valueOf(1300));
//
//
//        //when - 환전 오케스트레이션 실행
//        exchangeOrchestrationService.startKrwToFcySaga(exchangeRequest);
//
//        // then - 에러 상태 로그 저장 검증
//        verify(exchangeStateLogRepository).save(exchangeStateLogArgumentCaptor.capture());
//        assertEquals(EventType.KRW_DEBIT_ERROR, exchangeStateLogArgumentCaptor.getValue().getState());
//
//        // then - 지연 큐로 이벤트 발행 검증
//        verify(eventPublisher).publish(eq("exchange-events-delayed"), exchangeEventArgumentCaptor.capture());
//        assertEquals(EventType.KRW_DEBITED,exchangeEventArgumentCaptor.getValue().type());
//
//
//    }
//}