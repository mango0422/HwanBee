package baas.exchange.v2.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
@AllArgsConstructor
public class ExchangeRateResDto {
    private String registerationTime;
    private String bankOfKoreaRate;

}
