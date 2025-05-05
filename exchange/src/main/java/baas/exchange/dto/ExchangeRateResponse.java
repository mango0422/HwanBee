package baas.exchange.dto;

import baas.exchange.domain.ExchangeRate;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
@JsonIgnoreProperties(ignoreUnknown = true)
public record ExchangeRateResponse(

        @JsonProperty("cur_unit")
        String currencyCode,

        @JsonProperty("cur_nm")
        String currencyName,

        @JsonProperty("ttb")
        String ttb,

        @JsonProperty("tts")
        String tts,

        @JsonProperty("deal_bas_r")
        String dealBaseRate,

        @JsonProperty("bkpr")
        String bookPrice,

        @JsonProperty("yy_efee_r")
        String yearlyRate,

        @JsonProperty("ten_dd_efee_r")
        String tenDayRate,

        @JsonProperty("kftc_deal_bas_r")
        String seoulDealBaseRate,

        @JsonProperty("kftc_bkpr")
        String seoulBookPrice

) {
        public ExchangeRate toEntity() {
                return ExchangeRate.createExchangeRate(
                        currencyCode,
                        currencyName,
                        ttb,
                        tts,
                        dealBaseRate,
                        bookPrice,
                        yearlyRate,
                        tenDayRate,
                        seoulDealBaseRate,
                        seoulBookPrice
                );
        }
}
