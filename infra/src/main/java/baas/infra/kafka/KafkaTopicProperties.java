package baas.infra.kafka;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

/**
 * Kafka 토픽 관련 설정을 담는 클래스입니다.
 * <p>
 * 이 클래스는 애플리케이션에서 관리할 Kafka 토픽의 이름, 파티션 수, 복제 계수 등을 정의합니다.
 * Spring Boot의 {@code @ConfigurationProperties}를 사용하여 YAML 또는 프로퍼티 파일에서 설정을 로드합니다.
 * </p>
 *
 * @see org.springframework.boot.context.properties.ConfigurationProperties
 */
@ConfigurationProperties(prefix = "infra.kafka.admin")
@Validated
public class KafkaTopicProperties {

    private List<Topic> topics = new ArrayList<>();

    /**
     * 관리할 Kafka 토픽의 목록을 반환합니다.
     *
     * @return 토픽 객체 리스트
     */
    public List<Topic> getTopics() {
        return topics;
    }

    /**
     * Kafka 토픽 리스트를 설정합니다.
     *
     * @param topics 토픽 객체 리스트
     */
    public void setTopics(List<Topic> topics) {
        this.topics = topics;
    }

    /**
     * 개별 토픽의 속성을 정의하는 내부 static 클래스입니다.
     */
    public static class Topic {
        @NotBlank(message = "Topic name must not be blank")
        private String name;

        @Min(value = 3, message = "Number of partitions must be at least 3")
        private int partitions = 3; // 기본 파티션 수: 3

        @Min(value = 3, message = "Replication factor must be at least 1")
        private short replicationFactor = 3; // 기본 복제 계수: 3

        /**
         * 토픽 이름을 반환합니다.
         *
         * @return 토픽 이름
         */
        public String getName() {
            return name;
        }

        /**
         * 토픽 이름을 설정합니다.
         *
         * @param name 토픽 이름
         */
        public void setName(String name) {
            this.name = name;
        }

        /**
         * 파티션 수를 반환합니다.
         *
         * @return 파티션 수
         */
        public int getPartitions() {
            return partitions;
        }

        /**
         * 파티션 수를 설정합니다.
         *
         * @param partitions 파티션 수
         */
        public void setPartitions(int partitions) {
            this.partitions = partitions;
        }

        /**
         * 복제 계수를 반환합니다.
         *
         * @return 복제 계수
         */
        public short getReplicationFactor() {
            return replicationFactor;
        }

        /**
         * 복제 계수를 설정합니다.
         *
         * @param replicationFactor 복제 계수
         */
        public void setReplicationFactor(short replicationFactor) {
            this.replicationFactor = replicationFactor;
        }
    }
}
