package baas.exchange.v2.service;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.exchange.v2.domain.EventType;
import baas.exchange.v2.domain.ExchangeRequestSnapshot;
import baas.exchange.v2.domain.ExchangeStateLog;
import baas.exchange.v2.domain.ExchangeType;
import baas.exchange.v2.dto.ExchangeEvent;
import baas.exchange.v2.dto.request.ExchangeReqDto;
import baas.exchange.v2.dto.response.ExchangeRateResDto;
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

    private static final int MAX_RETRY_COUNT = 3;

    private final KrwAccountService krwAccountService;
    private final FcyAccountService fcyAccountService;
    private final EventPublisher<ExchangeEvent> eventPublisher;
    private final ExchangeStateLogRepository exchangeStateLogRepository;
    private final ExchangeRequestSnapshotRepository exchangeRequestSnapshotRepository;
    private final ExchangeRateService exchangeRateService;




    public void startKrwToFcySaga(ExchangeReqDto exchangeReqDto) {
        String exchangeId = UUID.randomUUID().toString();

        CurrencyCode currency = exchangeReqDto.currencyCode();

        // 1) ExchangeRateService 로부터 실시간 환율 조회
        ExchangeRateResDto rateDto = exchangeRateService.fetchLatest(currency);
        // rateDto.getBankOfKoreaRate() 가 "1,375.70" 같은 형식으로 넘어옴
        BigDecimal fxRate = new BigDecimal(
                rateDto.getBankOfKoreaRate().replaceAll(",", "")
        );

        // 2) 외화 스냅샷, 초기 로그 저장
        saveFcySnapshotAndInitialLog(
                exchangeId,
                exchangeReqDto.krwAccount(),
                exchangeReqDto.fcyAccount(),
                exchangeReqDto.krwAmount(),
                fxRate
        );

        // 3) 원화 차감 시도 이벤트 발행 (retryCount=0)
        ExchangeEvent initialEvent = new ExchangeEvent(
                exchangeId,
                EventType.KRW_DEBITED,
                exchangeReqDto.krwAccount(),
                exchangeReqDto.fcyAccount(),
                exchangeReqDto.krwAmount(),
                0,
                fxRate
        );
        debitKrwAndPublishEvent(initialEvent);

    }

    @Transactional("fcyTransactionManager")
    protected void saveFcySnapshotAndInitialLog(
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
        exchangeRequestSnapshotRepository.save(snapshot);

        ExchangeStateLog initialLog = ExchangeStateLog.builder()
                .sagaId(sagaId)
                .state(EventType.KRW_DEBITED)
                .detail(krwAccount)
                .build();
        exchangeStateLogRepository.save(initialLog);
    }


    @Transactional("krwTransactionManager")
    protected void debitKrwAndPublishEvent(ExchangeEvent event) {
        String sagaId      = event.sagaId();
        String krwAccount  = event.krwAccount();
        String fcyAccount  = event.fcyAccount();
        BigDecimal amount  = event.amount();
        int retryCount     = event.retryCount();
        BigDecimal fxRate = event.fxRate();

        try {
            // 1) 원화 계좌 차감
            krwAccountService.debit(krwAccount, amount);

            // 2) 외화 DB에 차감 완료 로그
            ExchangeStateLog finishedLog = ExchangeStateLog.builder()
                    .sagaId(sagaId)
                    .state(EventType.KRW_DEBITED_FINISHED)
                    .detail(krwAccount)
                    .build();
            exchangeStateLogRepository.save(finishedLog);

            // 3) 다음 단계 이벤트 발행 (retryCount=0으로 초기화하거나 상관없음)
            ExchangeEvent nextEvent = new ExchangeEvent(
                    sagaId,
                    EventType.KRW_DEBITED,
                    krwAccount,
                    fcyAccount,
                    amount,
                    0,
                    fxRate
            );
            eventPublisher.publish("exchange-events", nextEvent);

        } catch (Exception ex) {
            // 4) 외화 DB에 실패 로그 저장
            ExchangeStateLog errorLog = ExchangeStateLog.builder()
                    .sagaId(sagaId)
                    .state(EventType.KRW_DEBIT_ERROR)
                    .detail(ex.getMessage())
                    .build();
            exchangeStateLogRepository.save(errorLog);

            // 5) retryCount < MAX_RETRIES인 경우에만 재발행
            if (retryCount < MAX_RETRY_COUNT) {
                ExchangeEvent retryEvent = new ExchangeEvent(
                        sagaId,
                        EventType.KRW_DEBITED,
                        krwAccount,
                        fcyAccount,
                        amount,
                        retryCount + 1,
                        fxRate
                );
                eventPublisher.publish("exchange-events-delayed", retryEvent);
            } else {
                // 재시도 한도를 넘은 경우 최종 실패 처리 로그
                ExchangeStateLog finalFailLog = ExchangeStateLog.builder()
                        .sagaId(sagaId)
                        .state(EventType.KRW_DEBITED_FAILED)
                        .detail("최대 재시도(" + MAX_RETRY_COUNT + ") 도달")
                        .build();
                exchangeStateLogRepository.save(finalFailLog);
            }

            // 원화 트랜잭션은 예외를 던져 롤백
            throw ex;
        }
    }



}
