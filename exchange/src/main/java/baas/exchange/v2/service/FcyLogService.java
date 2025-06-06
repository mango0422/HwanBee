package baas.exchange.v2.service;

import baas.exchange.v2.domain.EventType;
import baas.exchange.v2.domain.ExchangeRequestSnapshot;
import baas.exchange.v2.domain.ExchangeStateLog;
import baas.exchange.v2.domain.ExchangeType;
import baas.exchange.v2.dto.ExchangeEvent;
import baas.exchange.v2.repository.ExchangeRequestSnapshotRepository;
import baas.exchange.v2.repository.ExchangeStateLogRepository;
import baas.infra.core.EventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class FcyLogService {

    private final ExchangeRequestSnapshotRepository snapshotRepo;
    private final ExchangeStateLogRepository stateLogRepo;
    private final EventPublisher<ExchangeEvent> eventPublisher;

    /**
     * @Transactional("fcyTransactionManager")
     * 1) ExchangeRequestSnapshot에 처음 스냅샷(원화 금액, 환율 등) 저장
     * 2) ExchangeStateLog에 초기 로그(EventType.KRW_DEBITED) 저장
     */
    @Transactional("fcyTransactionManager")
    public void saveSnapshotAndInitialLog(
            String sagaId,
            String krwAccount,
            String fcyAccount,
            BigDecimal krwAmount,
            BigDecimal fxRate
    ) {
        ExchangeRequestSnapshot snapshot = ExchangeRequestSnapshot.builder()
                .exchangeId(sagaId)
                .krwAccount(krwAccount)
                .fcyAccount(fcyAccount)
                .krwAmount(krwAmount)
                .fxRate(fxRate)
                .status(ExchangeType.PENDING)
                .build();
        snapshotRepo.save(snapshot);

        ExchangeStateLog initialLog = ExchangeStateLog.builder()
                .sagaId(sagaId)
                .state(EventType.KRW_DEBITED)
                .detail(krwAccount)
                .build();
        stateLogRepo.save(initialLog);
    }

    /**
     * @Transactional("fcyTransactionManager")
     * - FCY DB에 “원화 차감 완료(=KRW_DEBITED_FINISHED)” 로그 저장
     * - Kafka “exchange-events” 토픽으로 KRW_DEBITED 이벤트 발행
     */
    @Transactional("fcyTransactionManager")
    public void saveFcySuccessLogAndPublishEvent(
            String sagaId,
            String krwAccount,
            String fcyAccount,
            BigDecimal krwAmount,
            BigDecimal fxRate
    ) {
        ExchangeStateLog finishedLog = ExchangeStateLog.builder()
                .sagaId(sagaId)
                .state(EventType.KRW_DEBITED_FINISHED)
                .detail(krwAccount)
                .build();
        stateLogRepo.save(finishedLog);

        log.info("[FcyLogService] KRW_DEBITED_FINISHED 저장 완료. 이제 이벤트 발행 → sagaId={}, krw={}, fcy={}, krwAmt={}, fxRate={}",
                sagaId, krwAccount, fcyAccount, krwAmount, fxRate);

        ExchangeEvent successEvent = new ExchangeEvent(
                sagaId,
                EventType.KRW_DEBITED,      // 외화 적립 단계로 넘어갈 이벤트
                krwAccount,
                fcyAccount,
                krwAmount,
                0,                          // retryCount = 0 (첫 시도)
                fxRate
        );
        eventPublisher.publish("exchange-events", successEvent);
        log.info("[FcyLogService] KRW_DEBITED 이벤트 발행 완료 → {}", successEvent);
    }

    /**
     * @Transactional("fcyTransactionManager")
     * - FCY DB에 “원화 차감 실패(=KRW_DEBIT_ERROR)” 로그 저장
     * - Kafka “exchange-events-delayed” 토픽으로 “KRW_DEBITED(retryCount=1)” 이벤트 발행
     */
    @Transactional("fcyTransactionManager")
    public void saveFcyErrorLogAndPublishRetryEvent(
            String sagaId,
            String krwAccount,
            String fcyAccount,
            BigDecimal krwAmount,
            BigDecimal fxRate
    ) {
        ExchangeStateLog errorLog = ExchangeStateLog.builder()
                .sagaId(sagaId)
                .state(EventType.KRW_DEBIT_ERROR)
                .detail(krwAccount)
                .build();
        stateLogRepo.save(errorLog);

        ExchangeEvent retryEvent = new ExchangeEvent(
                sagaId,
                EventType.KRW_DEBITED,
                krwAccount,
                fcyAccount,
                krwAmount,
                1,      // retryCount = 1
                fxRate
        );
        eventPublisher.publish("exchange-events-delayed", retryEvent);
    }
}
