package baas.infra.kafka;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "infra.kafka.admin")
@Validated
public class KafkaTopicProperties {

    private List<Topic> topics = new ArrayList<>();

    public List<Topic> getTopics() {
        return topics;
    }

    public void setTopics(List<Topic> topics) {
        this.topics = topics;
    }

    public static class Topic {
        @NotBlank(message = "Topic name must not be blank")
        private String name;

        @Min(value = 3, message = "Number of partitions must be at least 3")
        private int partitions = 3; // 기본 파티션 수: 1

        @Min(value = 3, message = "Replication factor must be at least 1")
        private short replicationFactor = 3; // 기본 복제 계수: 3

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getPartitions() {
            return partitions;
        }

        public void setPartitions(int partitions) {
            this.partitions = partitions;
        }

        public short getReplicationFactor() {
            return replicationFactor;
        }

        public void setReplicationFactor(short replicationFactor) {
            this.replicationFactor = replicationFactor;
        }
    }
}
