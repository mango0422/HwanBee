package baas.infra.kafka.config;

import baas.infra.kafka.KafkaTopicProperties;
import org.apache.kafka.clients.admin.NewTopic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Kafka 토픽 자동 생성 설정을 담당하는 Spring {@code @Configuration} 클래스입니다.
 * <p>
 * 이 클래스는 {@code infra.kafka.enable-topic-auto-create} 프로퍼티가 {@code true}일 때만 활성화됩니다.
 * 주로 애플리케이션에서 관리할 Kafka 토픽을 자동으로 생성하기 위한 설정을 포함합니다.
 * </p>
 */
@Configuration
@ConditionalOnProperty(name = "infra.kafka.enable-topic-auto-create", havingValue = "true", matchIfMissing = false)
public class KafkaTopicConfig {

    private static final Logger log = LoggerFactory.getLogger(KafkaTopicConfig.class); // 로거 선언
    private final KafkaTopicProperties properties;

    /**
     * KafkaTopicConfig 생성자.
     *
     * @param properties 토픽 설정을 담은 KafkaTopicProperties 객체
     */
    public KafkaTopicConfig(KafkaTopicProperties properties) {
        this.properties = properties;
    }

    /**
     * 애플리케이션에서 관리할 Kafka 토픽 목록을 반환합니다.
     *
     * @return 토픽 리스트
     */
    @Bean
    public List<NewTopic> kafkaTopics() {
        if (properties.getTopics() == null || properties.getTopics().isEmpty()) {
            log.info("No topics configured for auto-creation under 'infra.kafka.admin.topics'.");
            return List.of(); // 빈 리스트 반환
        }
        log.info("Attempting to auto-create the following Kafka topics based on configuration:");
        properties.getTopics().forEach(topic ->
                log.info(" - Topic: {}, Partitions: {}, Replicas: {}",
                        topic.getName(), topic.getPartitions(), topic.getReplicationFactor())
        );
        return properties.getTopics().stream()
                .map(topic -> TopicBuilder.name(topic.getName())
                        .partitions(topic.getPartitions()) // YAML에 없으면 Topic 클래스의 기본값 사용
                        .replicas(topic.getReplicationFactor()) // YAML에 없으면 Topic 클래스의 기본값 사용
                        .build())
                .collect(Collectors.toList());
    }
}