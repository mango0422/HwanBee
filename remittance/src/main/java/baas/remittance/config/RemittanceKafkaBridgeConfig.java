package baas.remittance.config;

import baas.infra.core.EventPublisher;
import baas.remittance.error.RemittanceException.KafkaPublishException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;

@Configuration
public class RemittanceKafkaBridgeConfig {

    @Bean(name = "genericEventPublisher")
    public <T> EventPublisher<T> eventPublisher(KafkaTemplate<String, T> kafkaTemplate) {
        return (topic, message) -> kafkaTemplate.send(topic, message)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        throw new KafkaPublishException(ex);
                    }
                    // 성공 시 로깅, 메트릭 등
                });
    }

}
