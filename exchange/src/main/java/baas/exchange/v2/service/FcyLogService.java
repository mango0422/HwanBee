package baas.exchange.v2.service;

import baas.exchange.v2.config.ExchangeTopics;
import baas.exchange.v2.domain.EventType;
import baas.exchange.v2.domain.ExchangeRequestSnapshot;
import baas.exchange.v2.domain.ExchangeStateLog;
import baas.exchange.v2.domain.ExchangeType;
import baas.exchange.v2.dto.ExchangeEvent;
import baas.exchange.v2.repository.ExchangeRequestSnapshotRepository;
import baas.exchange.v2.repository.ExchangeStateLogRepository;
import baas.infra.core.EventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;


@Service
@RequiredArgsConstructor
public class FcyLogService {

    private final ExchangeRequestSnapshotRepository snapshotRepo;
    private final ExchangeStateLogRepository stateLogRepo;
    private final EventPublisher<ExchangeEvent> eventPublisher;

    @Transactional("fcyTransactionManager")
    public void saveSnapshotAndInitialLog(
            String sagaId, String krwAccount, String fcyAccount,
            BigDecimal krwAmount, BigDecimal fxRate
    ) {
        snapshotRepo.save(ExchangeRequestSnapshot.builder()
                .exchangeId(sagaId)
                .krwAccount(krwAccount)
                .fcyAccount(fcyAccount)
                .krwAmount(krwAmount)
                .fxRate(fxRate)
                .status(ExchangeType.PENDING)
                .build());

        stateLogRepo.save(ExchangeStateLog.builder()
                .sagaId(sagaId)
                .state(EventType.KRW_DEBITED)
                .detail(krwAccount)
                .build());
    }

    @Transactional("fcyTransactionManager")
    public void saveFcySuccessLogAndPublishEvent(
            String sagaId, String krwAccount, String fcyAccount,
            BigDecimal krwAmount, BigDecimal fxRate
    ) {
        stateLogRepo.save(ExchangeStateLog.builder()
                .sagaId(sagaId)
                .state(EventType.KRW_DEBITED_FINISHED)
                .detail(krwAccount)
                .build());

        ExchangeEvent successEvent = new ExchangeEvent(
                sagaId,
                EventType.KRW_DEBITED,
                krwAccount,
                fcyAccount,
                krwAmount,
                0,
                fxRate
        );
        eventPublisher.publish(ExchangeTopics.DEBITED, successEvent);
    }

    @Transactional("fcyTransactionManager")
    public void saveFcyErrorLogAndPublishRetryEvent(
            String sagaId, String krwAccount, String fcyAccount,
            BigDecimal krwAmount, BigDecimal fxRate
    ) {
        stateLogRepo.save(ExchangeStateLog.builder()
                .sagaId(sagaId)
                .state(EventType.KRW_DEBIT_ERROR)
                .detail(krwAccount)
                .build());

        ExchangeEvent retryEvent = new ExchangeEvent(
                sagaId,
                EventType.KRW_DEBITED,
                krwAccount,
                fcyAccount,
                krwAmount,
                1,
                fxRate
        );
        eventPublisher.publish(ExchangeTopics.RETRY, retryEvent);
    }
}

