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
 * Spring Boot의 `@ConfigurationProperties`를 사용하여 YAML 또는 Properties 파일에서
 * Kafka 설정 값을 자동으로 주입받습니다.
 */
@Component
@ConfigurationProperties(prefix = "infra.kafka")
public class KafkaClusterProperties {

    /** Kafka 브로커 서버 목록 (예: "localhost:9092") */
    private List<String> bootstrapServers = List.of("localhost:9092");
    /** 프로듀서에 대한 `acks` 설정. "all"은 모든 ISR이 메시지를 받았음을 보장합니다. */
    private String acks                   = "all";
    /** 프로듀서 전송 실패 시 재시도 횟수 */
    private int retries                   = 3;
    /** 프로듀서가 한 번에 보낼 수 있는 최대 배치 크기 (바이트) */
    private int batchSize                 = 16384;
    /** 프로듀서가 메시지를 보내기 전까지 대기하는 시간 (밀리초) */
    private int lingerMs                  = 1;
    /** 트랜잭션 타임아웃 기간 */
    private Duration transactionalTimeout = Duration.ofSeconds(60);
    /** 트랜잭션 활성화 여부 */
    private boolean enableTransactions    = false;
    /** 사용자가 정의할 수 있는 추가 Kafka 속성 */
    private Map<String, String> custom    = new HashMap<>();

    /**
     * Kafka 프로듀서 설정을 빌드하여 반환합니다.
     * 기본 설정과 함께 `custom` 속성에 정의된 추가 설정이 포함됩니다.
     *
     * @return Kafka 프로듀서 설정을 담은 맵
     */
    public Map<String, Object> buildProducerConfigs() {
        Map<String, Object> m = new HashMap<>();
        m.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, String.join(",", bootstrapServers));
        m.put(ProducerConfig.ACKS_CONFIG,                acks);
        m.put(ProducerConfig.RETRIES_CONFIG,             retries);
        m.put(ProducerConfig.BATCH_SIZE_CONFIG,          batchSize);
        m.put(ProducerConfig.LINGER_MS_CONFIG,           lingerMs);
        m.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,   StringSerializer.class);
        m.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        // 추가 커스터마이징
        m.putAll(custom);
        return m;
    }

    /**
     * Kafka 컨슈머 설정을 빌드하여 반환합니다.
     * 기본 설정과 함께 `custom` 속성에 정의된 추가 설정이 포함됩니다.
     *
     * @return Kafka 컨슈머 설정을 담은 맵
     */
    public Map<String, Object> buildConsumerConfigs() {
        Map<String, Object> m = new HashMap<>();
        m.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, String.join(",", bootstrapServers));
        m.put(ConsumerConfig.GROUP_ID_CONFIG, "infra-default-group");
        m.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        m.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        m.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        if (enableTransactions) {
            m.put(ProducerConfig.TRANSACTION_TIMEOUT_CONFIG,
                    (int) transactionalTimeout.toMillis());
            m.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        }
        // custom consumer props
        m.putAll(custom);
        return m;
    }

    // --- Getter와 Setter 메소드 ---

    public Duration getTransactionalTimeout() { return transactionalTimeout; }
    public void setTransactionalTimeout(Duration transactionalTimeout) {
        this.transactionalTimeout = transactionalTimeout;
    }
    public boolean isEnableTransactions() { return enableTransactions; }
    public void setEnableTransactions(boolean enableTransactions) {
        this.enableTransactions = enableTransactions;
    }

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

    public Map<String, String> getCustom() {
        return custom;
    }

    public void setCustom(Map<String, String> custom) {
        this.custom = custom;
    }

}