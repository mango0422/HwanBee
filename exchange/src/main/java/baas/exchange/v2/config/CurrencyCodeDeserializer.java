package baas.exchange.v2.config;

import baas.exchange.v2.domain.CurrencyCode;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

public class CurrencyCodeDeserializer extends JsonDeserializer<CurrencyCode> {

    @Override
    public CurrencyCode deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String code = p.getText();
        try {
            return CurrencyCode.fromCode(code);
        } catch (IllegalArgumentException e) {
            // 필요시 로그 찍기 또는 기본값 반환도 가능
            return null;
        }
    }
}
