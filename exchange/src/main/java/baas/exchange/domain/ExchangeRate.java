package baas.exchange.domain;
import baas.exchange.dto.ExchangeRateResponse;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

@Getter
@Entity
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExchangeRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 통화 코드 (ex. USD)
    private String currencyCode;

    // 통화명 (ex. 미국 달러)
    private String currencyName;

    // 송금 받을 때 (TTB: Telegraphic Transfer Buying)
    private String buyRate;

    // 송금 보낼 때 (TTS: Telegraphic Transfer Selling)
    private String sellRate;

    // 매매 기준율
    private String baseRate;

    // 장부 가격
    private String bookRate;

    // 연환가료율
    private String yearlyRate;

    // 10일 환가료율
    private String tenDayRate;

    // 서울 외국환중개 매매기준율
    private String seoulBaseRate;

    // 서울 외국환중개 장부가격
    private String seoulBookRate;


    @Builder(access = AccessLevel.PRIVATE)
    private ExchangeRate(
            String currencyCode,
            String currencyName,
            String buyRate,
            String sellRate,
            String baseRate,
            String bookRate,
            String yearlyRate,
            String tenDayRate,
            String seoulBaseRate,
            String seoulBookRate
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

    public static ExchangeRate createExchangeRate(String currencyCode, String currencyName, String ttb, String tts, String dealBaseRate, String bookPrice, String yearlyRate, String tenDayRate, String seoulDealBaseRate, String seoulBookPrice) {
        return ExchangeRate.builder()
                .currencyCode(currencyCode)
                .currencyName(currencyName)
                .buyRate(ttb)
                .sellRate(tts)
                .baseRate(dealBaseRate)
                .bookRate(bookPrice)
                .yearlyRate(yearlyRate)
                .tenDayRate(tenDayRate)
                .seoulBaseRate(seoulDealBaseRate)
                .seoulBookRate(seoulBookPrice)
                .build();
    }
}
