package baas.exchange.exim;

import baas.exchange.config.EximConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "eximClient",
        url = "https://www.koreaexim.go.kr/site/program/financial",
        configuration = {EximConfig.class}
)
public interface EximClient {
    @GetMapping(value = "/exchangeJSON", produces = "application/json")
    String getEximData(
            @RequestParam("authkey") String authKey,
            @RequestParam("searchdate") String searchDate,
            @RequestParam("data") String dataType
    );
}
