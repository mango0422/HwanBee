package baas.exchange.v2.controller;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.common.response.SuccessResponse;
import baas.exchange.v2.dto.response.ExchangeRateItemDto;
import baas.exchange.v2.dto.response.ExchangeRateResDto;
import baas.exchange.v2.service.ExchangeRateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/exchange/v1")
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;

    @GetMapping("/rate")
    public ResponseEntity<ExchangeRateResDto> getLatestExchangeRate(@RequestParam(name = "currency", defaultValue = "USD") CurrencyCode currency) {
        ExchangeRateResDto dto = exchangeRateService.fetchLatest(currency);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/rates")
    public ResponseEntity<List<ExchangeRateItemDto>> getAllExchangeRates() {
        List<ExchangeRateItemDto> list = exchangeRateService.fetchAll();
        return ResponseEntity.ok(list);
    }
}
