package baas.exchange.v2.service.batch;

import baas.exchange.v2.domain.EventType;
import baas.exchange.v2.domain.ExchangeRequestSnapshot;
import baas.exchange.v2.domain.ExchangeType;
import baas.exchange.v2.dto.ExchangeEvent;
import baas.exchange.v2.repository.ExchangeRequestSnapshotRepository;
import baas.infra.core.EventPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompensationBatchJobTest {

    @Mock
    ExchangeRequestSnapshotRepository exchangeRequestSnapshotRepository;

    @Mock
    EventPublisher<ExchangeEvent> eventPublisher;

    // 테스트 대상
    @InjectMocks
    CompensationBatchJob compensationBatchJob;

    @Captor
    ArgumentCaptor<ExchangeEvent> exchangeEventArgumentCaptor;



    @Test
    void retryFailed_publishesPending() {

        //given
        // PENDING 상태 스냅샷 리턴하도록 설정
        String exchangeId = UUID.randomUUID().toString();
        ExchangeRequestSnapshot exchangeRequestSnapshot = new ExchangeRequestSnapshot(
                exchangeId, "KRW123", "FCY456", BigDecimal.valueOf(1300), BigDecimal.valueOf(1),BigDecimal.ONE,
                ExchangeType.PENDING
        );


        when(exchangeRequestSnapshotRepository.findByStatus(ExchangeType.PENDING))
        .thenReturn(List.of(exchangeRequestSnapshot));

        //when
        // 배치 메서드 호출
        compensationBatchJob.retryFailed();

        //then
        // 재발행 이벤트 검증
        verify(eventPublisher).publish(eq("exchange-events"), exchangeEventArgumentCaptor.capture());
        ExchangeEvent event = exchangeEventArgumentCaptor.getValue();
        assertEquals(exchangeId, event.sagaId());
        assertEquals(EventType.KRW_DEBITED, event.type());

    }
}