package baas.exchange.v2.service;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.exchange.v2.domain.EventType;
import baas.exchange.v2.domain.ExchangeRequestSnapshot;
import baas.exchange.v2.domain.ExchangeStateLog;
import baas.exchange.v2.domain.ExchangeType;
import baas.exchange.v2.dto.ExchangeEvent;
import baas.exchange.v2.dto.request.ExchangeReqDto;
import baas.exchange.v2.dto.response.ExchangeRateResDto;
import baas.exchange.v2.dto.response.ExchangeResDto;
import baas.exchange.v2.exception.ExchangeErrorCode;
import baas.exchange.v2.exception.ExchangeErrorException;
import baas.exchange.v2.repository.ExchangeRequestSnapshotRepository;
import baas.exchange.v2.repository.ExchangeStateLogRepository;
import baas.infra.core.EventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExchangeOrchestrationService {

    private final KrwDebitService krwDebitService;                 // 원화 차감 전용 로직
    private final FcyLogService fcyLogService;                     // 외화 로그 + 이벤트 전용 로직
    private final ExchangeRateService exchangeRateService;         // 환율 조회 서비스

    /**
     * 1) 환율 조회
     * 2) FCY DB에 “스냅샷 저장 + 초기 로그(KRW_DEBITED)”
     * 3) KRW 전용 서비스에 “원화 차감 시도” 위임
     */
    public void startKrwToFcySaga(ExchangeReqDto dto) {
        // 1) 실시간 환율 조회
        CurrencyCode currency = dto.currencyCode();
        ExchangeRateResDto rateDto = exchangeRateService.fetchLatest(currency);
        BigDecimal fxRate;
        try {
            fxRate = new BigDecimal(rateDto.getBankOfKoreaRate().replaceAll(",", ""));
        } catch (Exception ex) {
            throw new ExchangeErrorException(ExchangeErrorCode.EXCHANGE_PARSING_FAILED);
        }

        // 고유 사가 ID 생성
        String sagaId = UUID.randomUUID().toString();

        // 2) FCY DB에 스냅샷 저장 + 초기 상태 로그
        fcyLogService.saveSnapshotAndInitialLog(
                sagaId,
                dto.krwAccount(),
                dto.fcyAccount(),
                dto.krwAmount(),
                fxRate
        );

        // 3) KRW 전용 서비스에게 원화 차감 시도 위임
        krwDebitService.debitKrwAndRegisterCallbacks(
                sagaId,
                dto.krwAccount(),
                dto.fcyAccount(),
                dto.krwAmount(),
                fxRate
        );

        //return new ExchangeResDto(dto.krwAccount(), dto.fcyAccount());
    }
}
