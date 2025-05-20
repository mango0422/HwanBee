package baas.exchange.config;

import baas.exchange.exim.EximErrorDecoder;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.codec.Encoder;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@RequiredArgsConstructor
public class EximConfig {

    private final ObjectMapper objectMapper;

    @Bean
    public EximErrorDecoder commonFeignErrorDecoder() {
        return new EximErrorDecoder(objectMapper);
    }

    @Bean
    public Encoder formEncoder() {
        return new feign.form.FormEncoder();
    }
}