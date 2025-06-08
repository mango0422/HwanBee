package baas.exchange.v2.controller;


import baas.common.response.SuccessResponse;
import baas.exchange.v2.dto.request.ExchangeReqDto;
import baas.exchange.v2.dto.response.ExchangeRateResDto;
import baas.exchange.v2.dto.response.ExchangeResDto;
import baas.exchange.v2.service.ExchangeOrchestrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/exchange/v1")
@RequiredArgsConstructor
public class ExchangeController {

    private final ExchangeOrchestrationService exchangeOrchestrationService;

    @PostMapping("/currency_exchange")
    public ResponseEntity<ExchangeResDto> exchange(@RequestBody ExchangeReqDto exchangeReqDto) {
        exchangeOrchestrationService.startKrwToFcySaga(exchangeReqDto);

        return ResponseEntity.ok(new ExchangeResDto(exchangeReqDto.krwAccount(),exchangeReqDto.fcyAccount()));
    }

    // TODO : 환전 내역 조회

}
