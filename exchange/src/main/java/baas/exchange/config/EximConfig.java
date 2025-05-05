package baas.exchange.config;

import baas.exchange.exim.EximErrorDecoder;
import feign.codec.Encoder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

@Import({EximErrorDecoder.class})
public class EximConfig {

    @Bean
    @ConditionalOnMissingBean(value = EximErrorDecoder.class)
    public EximErrorDecoder commonFeignErrorDecoder() {
        return new EximErrorDecoder();
    }

    @Bean
    Encoder formEncoder() {
        return new feign.form.FormEncoder();
    }
}
