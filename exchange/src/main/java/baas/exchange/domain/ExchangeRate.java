package baas.exchange.domain;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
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
}
