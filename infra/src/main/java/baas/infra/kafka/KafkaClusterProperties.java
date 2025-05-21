package baas.infra.kafka;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * `infra.kafka` 접두사로 시작하는 Kafka 클러스터 관련 속성들을 바인딩하는 클래스.
 */
@Component
@ConfigurationProperties(prefix = "infra.kafka")
public class KafkaClusterProperties {

    /** Kafka 브로커 서버 목록 (예: "localhost:9092") */
    private List<String> bootstrapServers = List.of("localhost:9092");

    // Producer용 옵션
    private String acks = "all";
    private int retries = 3;
    private int batchSize = 16384;
    private int lingerMs = 1;

    // Consumer용 옵션
    private String groupId = "infra-default-group";
    private String autoOffsetReset = "earliest";

    /** 트랜잭션 타임아웃 기간 */
    private Duration transactionalTimeout = Duration.ofSeconds(60);
    /** 트랜잭션 활성화 여부 */
    private boolean enableTransactions = false;

    /** 추가 Producer/Consumer용 커스텀 옵션 */
    private Map<String, String> producer = new HashMap<>();
    private Map<String, String> consumer = new HashMap<>();

    /**
     * Kafka 프로듀서 설정을 빌드하여 반환합니다.
     */
    public Map<String, Object> buildProducerConfigs() {
        Map<String, Object> m = new HashMap<>();
        m.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, String.join(",", bootstrapServers));
        m.put(ProducerConfig.ACKS_CONFIG, acks);
        m.put(ProducerConfig.RETRIES_CONFIG, retries);
        m.put(ProducerConfig.BATCH_SIZE_CONFIG, batchSize);
        m.put(ProducerConfig.LINGER_MS_CONFIG, lingerMs);
        m.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        m.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        if (enableTransactions) {
            m.put(ProducerConfig.TRANSACTION_TIMEOUT_CONFIG, (int) transactionalTimeout.toMillis());
            m.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        }
        m.putAll(producer); // 커스텀 Producer 옵션
        return m;
    }

    /**
     * Kafka 컨슈머 설정을 빌드하여 반환합니다.
     */
    public Map<String, Object> buildConsumerConfigs() {
        Map<String, Object> m = new HashMap<>();
        m.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, String.join(",", bootstrapServers));
        m.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        m.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        m.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        m.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, autoOffsetReset);
        m.putAll(consumer); // 커스텀 Consumer 옵션
        return m;
    }

    // === Getter & Setter (전부 명시) ===

    public List<String> getBootstrapServers() {
        return bootstrapServers;
    }

    public void setBootstrapServers(List<String> bootstrapServers) {
        this.bootstrapServers = bootstrapServers;
    }

    public String getAcks() {
        return acks;
    }

    public void setAcks(String acks) {
        this.acks = acks;
    }

    public int getRetries() {
        return retries;
    }

    public void setRetries(int retries) {
        this.retries = retries;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }

    public int getLingerMs() {
        return lingerMs;
    }

    public void setLingerMs(int lingerMs) {
        this.lingerMs = lingerMs;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getAutoOffsetReset() {
        return autoOffsetReset;
    }

    public void setAutoOffsetReset(String autoOffsetReset) {
        this.autoOffsetReset = autoOffsetReset;
    }

    public Duration getTransactionalTimeout() {
        return transactionalTimeout;
    }

    public void setTransactionalTimeout(Duration transactionalTimeout) {
        this.transactionalTimeout = transactionalTimeout;
    }

    public boolean isEnableTransactions() {
        return enableTransactions;
    }

    public void setEnableTransactions(boolean enableTransactions) {
        this.enableTransactions = enableTransactions;
    }

    public Map<String, String> getProducer() {
        return producer;
    }

    public void setProducer(Map<String, String> producer) {
        this.producer = producer;
    }

    public Map<String, String> getConsumer() {
        return consumer;
    }

    public void setConsumer(Map<String, String> consumer) {
        this.consumer = consumer;
    }
}
