package baas.exchange.controller;

import baas.exchange.domain.ExchangeRate;
import baas.exchange.dto.ExchangeRateRequestDto;
import baas.exchange.dto.ExchangeRateResponse;
import baas.exchange.service.ExchangeRateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/exchange-rates")
@RequiredArgsConstructor
public class AdminExchangeRateController {

    private final ExchangeRateService exchangeRateService;

    @PostMapping
    public ResponseEntity<List<ExchangeRate>> fetchAndSaveExchangeRates(@RequestBody ExchangeRateRequestDto requestDto) {
        List<ExchangeRate> response = exchangeRateService.fetchAndSaveRates(requestDto);
        return ResponseEntity.ok().body(response);
    }
}
