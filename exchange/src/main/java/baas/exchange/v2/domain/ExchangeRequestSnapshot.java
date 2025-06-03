package baas.exchange.v2.domain;

import baas.common.domain.BaseTimeEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;


@Entity
@Table(name= "exchange_request")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class ExchangeRequestSnapshot extends BaseTimeEntity {

    @Id
    private String exchangeId;
    private String krwAccount;
    private String fcyAccount;
    private BigDecimal krwAmount;
    private BigDecimal fcyAmount;
    private BigDecimal fxRate;
    private ExchangeType status;

    @Builder
    public ExchangeRequestSnapshot(String exchangeId ,String krwAccount, String fcyAccount, BigDecimal krwAmount, BigDecimal fcyAmount, BigDecimal fxRate, ExchangeType status) {

        this.exchangeId = exchangeId;
        this.krwAccount = krwAccount;
        this.fcyAccount = fcyAccount;
        this.krwAmount = krwAmount;
        this.fcyAmount = fcyAmount;
        this.fxRate = fxRate;
        this.status = status;

    }


}
