package baas.infra.kafka.config;

import baas.infra.kafka.KafkaTopicProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

// This class is used to register KafkaTopicProperties as a Spring Bean
// so that it can be injected into other components of the application.
// It does not contain any methods or fields, as its sole purpose is to
// enable configuration properties for Kafka topics.
@Configuration
@EnableConfigurationProperties(KafkaTopicProperties.class)
public class KafkaCommonPropertiesConfig {
}
