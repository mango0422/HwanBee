package baas.exchange.v2.dto.response;


import lombok.Builder;
import lombok.Getter;


@Getter
public class ExchangeRateItemDto {

    private final String currency;
    private final String registrationTime;
    private final String bankOfKoreaRate;

    @Builder
    private ExchangeRateItemDto(String currency, String registrationTime, String bankOfKoreaRate) {
        this.currency = currency;
        this.registrationTime = registrationTime;
        this.bankOfKoreaRate = bankOfKoreaRate;
    }
}

