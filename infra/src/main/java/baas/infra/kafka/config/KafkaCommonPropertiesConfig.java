package baas.infra.kafka.config;

import baas.infra.kafka.KafkaClusterProperties;
import baas.infra.kafka.KafkaTopicProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * KafkaTopicProperties 및 KafkaClusterProperties를 Bean으로 등록하는 Spring @Configuration 클래스입니다.
 * 별도의 메서드 없이 단순히 ConfigurationProperties를 활성화하는 역할만 담당합니다.
 */
@Configuration
@EnableConfigurationProperties({KafkaTopicProperties.class, KafkaClusterProperties.class})
public class KafkaCommonPropertiesConfig {
}
