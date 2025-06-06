package baas.exchange.v2.dto;

import baas.exchange.v2.domain.EventType;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.math.BigDecimal;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExchangeEvent {

    private String sagaId;
    private EventType type;
    private String krwAccount;
    private String fcyAccount;
    private BigDecimal amount;
    private int retryCount;
    private BigDecimal fxRate;

}
