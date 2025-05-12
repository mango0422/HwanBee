
package baas.exchange.domain;
import baas.exchange.dto.ExchangeRateResponse;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Entity
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExchangeRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 통화 코드 (ex. USD)
    private CurrencyCode currencyCode;

    // 통화명 (ex. 미국 달러)
    private String currencyName;

    // 송금 받을 때 (TTB: Telegraphic Transfer Buying)
    private BigDecimal buyRate;
    private BigDecimal sellRate;
    private BigDecimal baseRate;
    private BigDecimal bookRate;
    private BigDecimal yearlyRate;
    private BigDecimal tenDayRate;
    private BigDecimal seoulBaseRate;
    private BigDecimal seoulBookRate;

    @Builder(access = AccessLevel.PRIVATE)
    private ExchangeRate(
            CurrencyCode currencyCode,
            String currencyName,
            BigDecimal buyRate,
            BigDecimal sellRate,
            BigDecimal baseRate,
            BigDecimal bookRate,
            BigDecimal yearlyRate,
            BigDecimal tenDayRate,
            BigDecimal seoulBaseRate,
            BigDecimal seoulBookRate
    ) {
        this.currencyCode = currencyCode;
        this.currencyName = currencyName;
        this.buyRate = buyRate;
        this.sellRate = sellRate;
        this.baseRate = baseRate;
        this.bookRate = bookRate;
        this.yearlyRate = yearlyRate;
        this.tenDayRate = tenDayRate;
        this.seoulBaseRate = seoulBaseRate;
        this.seoulBookRate = seoulBookRate;
    }

    public static ExchangeRate createExchangeRate(
            CurrencyCode currencyCode,
            String currencyName,
            String ttb,
            String tts,
            String dealBaseRate,
            String bookPrice,
            String yearlyRate,
            String tenDayRate,
            String seoulDealBaseRate,
            String seoulBookPrice
    ) {
        return ExchangeRate.builder()
                .currencyCode(currencyCode)
                .currencyName(currencyName)
                .buyRate(parse(ttb))
                .sellRate(parse(tts))
                .baseRate(parse(dealBaseRate))
                .bookRate(parse(bookPrice))
                .yearlyRate(parse(yearlyRate))
                .tenDayRate(parse(tenDayRate))
                .seoulBaseRate(parse(seoulDealBaseRate))
                .seoulBookRate(parse(seoulBookPrice))
                .build();
    }
    private static BigDecimal parse(String str) {
        if (str == null || str.isBlank()) return BigDecimal.ZERO;
        try {
            return new BigDecimal(str.replace(",", "").trim());
        } catch (NumberFormatException e) {
            // 필요시 로깅
            return BigDecimal.ZERO;
        }
    }
}
