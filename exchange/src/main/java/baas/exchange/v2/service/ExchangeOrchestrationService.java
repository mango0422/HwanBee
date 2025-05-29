package baas.exchange.v2.service;

import baas.exchange.v2.domain.EventType;
import baas.exchange.v2.domain.ExchangeRequestSnapshot;
import baas.exchange.v2.domain.ExchangeStateLog;
import baas.exchange.v2.domain.ExchangeType;
import baas.exchange.v2.dto.ExchangeEvent;
import baas.exchange.v2.dto.request.ExchangeReqDto;
import baas.exchange.v2.repository.ExchangeRequestSnapshotRepository;
import baas.exchange.v2.repository.ExchangeStateLogRepository;
import baas.infra.core.CompensatableEventPublisher;
import baas.infra.core.EventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExchangeOrchestrationService {

    private final KrwAccountService krwAccountService;
    private final FcyAccountService fcyAccountService;
    private final EventPublisher<ExchangeEvent> eventPublisher;
    private final ExchangeStateLogRepository exchangeStateLogRepository;
    private final ExchangeRequestSnapshotRepository exchangeRequestSnapshotRepository;


    @Value("${exchange.fx.rate}") private BigDecimal fxRate;

    @Transactional("krwTransactionManager")
    public void startKrwToFcySaga(ExchangeReqDto exchangeReqDto) {
        String exchangeId = UUID.randomUUID().toString();

        exchangeRequestSnapshotRepository.save(
                ExchangeRequestSnapshot.builder()
                        .exchangeId(exchangeId)
                        .krwAccount(exchangeReqDto.krwAccount())
                        .fcyAccount(exchangeReqDto.fcyAccount())
                        .krwAmount(exchangeReqDto.krwAmount())
                        .fxRate(fxRate)
                        .status(ExchangeType.PENDING)
                .build());
        logState(exchangeId, EventType.KRW_DEBITED_STARTED, exchangeReqDto.krwAccount());



        // 트랜잭션 : krw 차감
        try {
            krwAccountService.debit(exchangeReqDto.krwAccount(), exchangeReqDto.krwAmount());
            logState(exchangeId, EventType.KRW_DEBITED_FINISHED, exchangeReqDto.krwAccount());

            // 이벤트 발행 : fcy 적립 처리로
            eventPublisher.publish("exchange-events", new ExchangeEvent(
                    exchangeId,
                    EventType.KRW_DEBITED_FINISHED,
                    exchangeReqDto.krwAccount(), exchangeReqDto.fcyAccount(), exchangeReqDto.krwAmount()
            ));
        } catch (Exception ex) {
            logState(exchangeId, EventType.KRW_DEBIT_ERROR, ex.getMessage());
            eventPublisher.publish("exchange-events-delayed", new ExchangeEvent(
                    exchangeId,
                    EventType.KRW_DEBITED,
                    exchangeReqDto.krwAccount(),
                    exchangeReqDto.fcyAccount(),
                    exchangeReqDto.krwAmount()
            ));
        }

    }

    private void logState(String exchangeId, EventType eventType, String detail) {
        exchangeStateLogRepository.save(ExchangeStateLog.builder()
                        .sagaId(exchangeId)
                        .state(eventType)
                        .detail(detail)
                .build());
    }
}
