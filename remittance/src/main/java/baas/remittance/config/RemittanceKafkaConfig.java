package baas.remittance.config;

import baas.infra.core.EventPublisher;
import baas.remittance.dto.RemittanceLog;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;

@Configuration
public class RemittanceKafkaConfig {

    /**
     * RemittanceLog 전용 EventPublisher 빈
     */
    @Bean
    public EventPublisher<RemittanceLog> remittanceLogPublisher(
            KafkaTemplate<String, Object> kafkaTemplate) {
        // Object 타입 KafkaTemplate 에 RemittanceLog 를 보내기
        return kafkaTemplate::send;
    }
}
