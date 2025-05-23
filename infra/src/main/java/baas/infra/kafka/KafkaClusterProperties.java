package baas.infra.kafka;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * `infra.kafka` 접두사로 시작하는 Kafka 클러스터 및 클라이언트 관련 프로퍼티를 정의하는 클래스입니다.
 * 이 클래스를 통해 애플리케이션의 Kafka 프로듀서 및 컨슈머의 다양한 동작을 외부 설정 파일(예: `application.properties`, `application.yml`)에서
 * 세밀하게 제어할 수 있습니다.
 */
@Component
@ConfigurationProperties(prefix = "infra.kafka") //
public class KafkaClusterProperties {

    /** Kafka 브로커 서버 목록입니다. 쉼표(,)로 구분하여 여러 서버를 지정할 수 있습니다. (예: "kafka1:9092,kafka2:9092") */
    private List<String> bootstrapServers = List.of("localhost:9092"); //

    // Producer용 기본 옵션
    /** 프로듀서가 메시지 전송 시 브로커로부터 받을 확인(acknowledgment) 수준입니다. (예: "all", "1", "0") */
    private String acks = "all"; //
    /** 메시지 전송 실패 시 프로듀서의 재시도 횟수입니다. */
    private int retries = 3; //
    /** 프로듀서가 한 번에 보낼 수 있는 데이터의 배치 크기(바이트 단위)입니다. */
    private int batchSize = 16384; //
    /** 프로듀서가 배치를 보내기 전에 추가적인 메시지를 기다리는 최대 시간(밀리초)입니다. */
    private int lingerMs = 1; //

    // Consumer용 기본 옵션
    /** 컨슈머가 속할 그룹의 ID입니다. 동일 그룹 내의 컨슈머들은 토픽의 파티션들을 나누어 소비합니다. */
    private String groupId = "infra-default-group"; //
    /** 초기 오프셋이 없거나 현재 오프셋이 더 이상 존재하지 않을 때 컨슈머가 시작할 위치입니다. (예: "earliest", "latest") */
    private String autoOffsetReset = "earliest"; //
    /**
     * Kafka 리스너 컨테이너에서 사용할 컨슈머 스레드의 동시 실행 개수입니다.
     * 기본값은 1이며, 이 값을 늘리면 단일 리스너 내에서 병렬 처리가 가능해집니다.
     * 주의: 토픽의 파티션 수보다 많은 동시성을 설정하더라도, 실제 활성화되는 스레드 수는 파티션 수를 초과하지 않습니다.
     */
    private int consumerConcurrency = 1; //

    /** Kafka 프로듀서 트랜잭션 사용 시 타임아웃 기간입니다. */
    private Duration transactionalTimeout = Duration.ofSeconds(60); //
    /** Kafka 프로듀서 트랜잭션의 활성화 여부를 결정합니다. */
    private boolean enableTransactions = false; //

    /** 프로듀서에 적용할 추가적인 커스텀 Kafka 옵션입니다. 키-값 형태로 지정합니다. */
    private Map<String, String> producer = new HashMap<>(); //
    /** 컨슈머에 적용할 추가적인 커스텀 Kafka 옵션입니다. 키-값 형태로 지정합니다. */
    private Map<String, String> consumer = new HashMap<>(); //

    // --- 추가된 Producer 속성 ---
    /**
     * 프로듀서 클라이언트 ID의 접두사입니다.
     * 실제 클라이언트 ID는 "접두사-System.nanoTime()" 형식으로 동적으로 생성되어 각 프로듀서 인스턴스를 식별합니다.
     * 예: "infra-producer-1234567890"
     */
    private String producerClientIdPrefix = "infra-producer"; //
    /**
     * 프로듀서의 메시지 전송에 대한 전체 타임아웃(밀리초 단위, Kafka ProducerConfig의 `delivery.timeout.ms`에 해당)입니다.
     * 이 시간 내에 메시지 전송이 성공적으로 완료(ACK 수신 포함)되지 않으면 실패로 간주됩니다.
     */
    private Duration producerDeliveryTimeout = Duration.ofSeconds(120); //
    /**
     * 프로듀서가 Kafka 브로커로 요청을 보낸 후 응답을 기다리는 최대 시간(밀리초 단위, Kafka ProducerConfig의 `request.timeout.ms`에 해당)입니다.
     */
    private Duration producerRequestTimeout = Duration.ofSeconds(30); //
    /**
     * 프로듀서가 전송하는 메시지의 압축 타입입니다. (Kafka ProducerConfig의 `compression.type`에 해당)
     * 사용 가능한 값: "none", "gzip", "snappy", "lz4", "zstd".
     */
    private String compressionType = "snappy"; //

    // --- 추가된 Consumer 속성 ---
    /**
     * 컨슈머 클라이언트 ID의 접두사입니다.
     * 실제 클라이언트 ID는 "접두사-System.nanoTime()" 형식으로 동적으로 생성되어 각 컨슈머 인스턴스를 식별합니다.
     * 예: "infra-consumer-1234567890"
     */
    private String consumerClientIdPrefix = "infra-consumer"; //
    /**
     * 컨슈머의 오프셋 자동 커밋 활성화 여부입니다. (Kafka ConsumerConfig의 `enable.auto.commit`에 해당)
     * `false`로 설정 시, {@code @KafkaListener} 등에서 수동으로 오프셋을 커밋해야 합니다.
     */
    private boolean enableAutoCommit = false; //
    /**
     * 컨슈머 세션 타임아웃(밀리초 단위, Kafka ConsumerConfig의 `session.timeout.ms`에 해당)입니다.
     * 이 시간 동안 컨슈머로부터 하트비트가 없으면, 브로커는 해당 컨슈머가 비정상 종료된 것으로 간주하고 그룹 리밸런싱을 시작합니다.
     */
    private Duration sessionTimeout = Duration.ofSeconds(45); //
    /**
     * 컨슈머 하트비트 간격(밀리초 단위, Kafka ConsumerConfig의 `heartbeat.interval.ms`에 해당)입니다.
     * `session.timeout.ms` 값보다 낮아야 하며, 일반적으로 1/3 수준으로 설정하는 것이 권장됩니다.
     */
    private Duration heartbeatInterval = Duration.ofSeconds(10); //
    /**
     * 컨슈머의 `poll()` 메소드 호출 간격의 최대 허용 시간(밀리초 단위, Kafka ConsumerConfig의 `max.poll.interval.ms`에 해당)입니다.
     * 이 시간 내에 다음 `poll()`이 호출되지 않으면 컨슈머는 그룹에서 제외됩니다. 메시지 처리 시간에 따라 적절히 조정해야 합니다.
     */
    private Duration maxPollInterval = Duration.ofSeconds(300); //
    /**
     * 컨슈머가 단일 `poll()` 호출에서 반환받는 최대 레코드 수입니다. (Kafka ConsumerConfig의 `max.poll.records`에 해당)
     */
    private int maxPollRecords = 500; //
    /**
     * 컨슈머가 브로커로부터 데이터를 가져올 때 요청하는 최소 데이터 크기(바이트 단위, Kafka ConsumerConfig의 `Workspace.min.bytes`에 해당)입니다.
     */
    private int fetchMinBytes = 1; //
    /**
     * 컨슈머가 `Workspace.min.bytes` 만큼의 데이터가 쌓일 때까지 브로커에서 대기하는 최대 시간(밀리초 단위, Kafka ConsumerConfig의 `Workspace.max.wait.ms`에 해당)입니다.
     */
    private Duration fetchMaxWait = Duration.ofMillis(500); //
    /**
     * 컨슈머의 격리 수준입니다. (Kafka ConsumerConfig의 `isolation.level`에 해당)
     * "read_committed"는 트랜잭션으로 커밋된 메시지만 읽으며, "read_uncommitted"는 모든 메시지(커밋되지 않은 메시지 포함)를 읽습니다.
     */
    private String isolationLevel = "read_uncommitted"; //

    /**
     * DLT (Dead Letter Topic) 관련 설정을 포함하는 객체입니다.
     */
    @NestedConfigurationProperty //
    private DltProperties dlt = new DltProperties(); //

    /**
     * DLT (Dead Letter Topic) 구성을 위한 세부 프로퍼티를 정의하는 내부 정적 클래스입니다.
     */
    public static class DltProperties {
        /** DLT 기능을 전역적으로 활성화할지 여부를 결정합니다. */
        private boolean enabled = false; //
        /** 원본 토픽 이름에 추가될 DLT 토픽의 접미사입니다. (예: ".DLT" -> 원본토픽명.DLT) */
        private String topicSuffix = ".DLT"; //
        /** DLT로 사용될 토픽이 자동으로 생성될 경우의 기본 파티션 수입니다. */
        private int numPartitions = 1; //
        /** DLT로 사용될 토픽이 자동으로 생성될 경우의 기본 복제 계수(Replication Factor)입니다. 운영 환경에서는 브로커 가용성을 고려하여 적절히 조정해야 합니다. */
        private short replicationFactor = 1; //
        /** 메시지 처리 실패 시 DLT로 전송하기 전까지의 최대 재시도 횟수입니다. 초기 시도를 포함한 총 시도 횟수입니다. (예: 3이면 최초 1번 + 재시도 2번 = 총 3번 시도 후 DLT로 전송) */
        private long retryAttempts = 3L; //
        /** 재시도 간의 대기 시간(밀리초 단위)입니다. */
        private long retryIntervalMs = 1000L; //


        public boolean isEnabled() { return enabled; } //
        public void setEnabled(boolean enabled) { this.enabled = enabled; } //
        public String getTopicSuffix() { return topicSuffix; } //
        public void setTopicSuffix(String topicSuffix) { this.topicSuffix = topicSuffix; } //
        public int getNumPartitions() { return numPartitions; } //
        public void setNumPartitions(int numPartitions) { this.numPartitions = numPartitions; } //
        public short getReplicationFactor() { return replicationFactor; } //
        public void setReplicationFactor(short replicationFactor) { this.replicationFactor = replicationFactor; } //
        public long getRetryAttempts() { return retryAttempts; } //
        public void setRetryAttempts(long retryAttempts) { this.retryAttempts = retryAttempts; } //
        public long getRetryIntervalMs() { return retryIntervalMs; } //
        public void setRetryIntervalMs(long retryIntervalMs) { this.retryIntervalMs = retryIntervalMs; } //
    }

    /**
     * 현재 설정된 프로퍼티들을 기반으로 Kafka 프로듀서 설정을 빌드하여 {@code Map} 형태로 반환합니다.
     * @return Kafka 프로듀서 설정을 담은 {@code Map<String, Object>} 객체
     */
    public Map<String, Object> buildProducerConfigs() {
        Map<String, Object> m = new HashMap<>(); //
        m.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, String.join(",", bootstrapServers)); //
        m.put(ProducerConfig.ACKS_CONFIG, acks); //
        m.put(ProducerConfig.RETRIES_CONFIG, retries); //
        m.put(ProducerConfig.BATCH_SIZE_CONFIG, batchSize); //
        m.put(ProducerConfig.LINGER_MS_CONFIG, lingerMs); //
        m.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class); //
        m.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class); //

        m.put(ProducerConfig.CLIENT_ID_CONFIG, producerClientIdPrefix + "-" + System.nanoTime()); //
        m.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, (int) producerDeliveryTimeout.toMillis()); //
        m.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, (int) producerRequestTimeout.toMillis()); //
        m.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, compressionType); //

        if (enableTransactions) { //
            m.put(ProducerConfig.TRANSACTION_TIMEOUT_CONFIG, (int) transactionalTimeout.toMillis()); //
            m.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true); //
        } else { //
            if ("all".equalsIgnoreCase(acks)) { //
                m.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true); //
            }
        }
        m.putAll(producer); //
        return m; //
    }

    /**
     * 현재 설정된 프로퍼티들을 기반으로 Kafka 컨슈머 설정을 빌드하여 {@code Map} 형태로 반환합니다.
     * {@link JsonDeserializer#TRUSTED_PACKAGES}에는 {@code baas.infra.kafka.model}, {@code java.util}, {@code java.lang}, {@code java.time}이 기본으로 포함됩니다.
     * {@link JsonDeserializer#USE_TYPE_INFO_HEADERS}는 {@code false}로 설정되어, 리스너 메소드에서 타입을 명시하는 것을 권장합니다.
     * @return Kafka 컨슈머 설정을 담은 {@code Map<String, Object>} 객체
     */
    public Map<String, Object> buildConsumerConfigs() {
        Map<String, Object> m = new HashMap<>(); //
        m.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, String.join(",", bootstrapServers)); //
        m.put(ConsumerConfig.GROUP_ID_CONFIG, groupId); //
        m.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class); //
        m.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class); //
        m.put(JsonDeserializer.TRUSTED_PACKAGES, "baas.infra.kafka.model,java.util,java.lang,java.time"); // CompensatableEvent가 LocalDateTime 사용
        m.put(JsonDeserializer.USE_TYPE_INFO_HEADERS, false); //
        m.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, autoOffsetReset); //

        m.put(ConsumerConfig.CLIENT_ID_CONFIG, consumerClientIdPrefix + "-" + System.nanoTime()); //
        m.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, enableAutoCommit); //
        m.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, (int) sessionTimeout.toMillis()); //
        m.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, (int) heartbeatInterval.toMillis()); //
        m.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, (int) maxPollInterval.toMillis()); //
        m.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, maxPollRecords); //
        m.put(ConsumerConfig.FETCH_MIN_BYTES_CONFIG, fetchMinBytes); //
        m.put(ConsumerConfig.FETCH_MAX_WAIT_MS_CONFIG, (int) fetchMaxWait.toMillis()); //
        m.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG, enableTransactions ? "read_committed" : isolationLevel); //

        m.putAll(consumer); //
        return m; //
    }

    // === Getter & Setter ===
    public List<String> getBootstrapServers() { return bootstrapServers; } //
    public void setBootstrapServers(List<String> bootstrapServers) { this.bootstrapServers = bootstrapServers; } //
    public String getAcks() { return acks; } //
    public void setAcks(String acks) { this.acks = acks; } //
    public int getRetries() { return retries; } //
    public void setRetries(int retries) { this.retries = retries; } //
    public int getBatchSize() { return batchSize; } //
    public void setBatchSize(int batchSize) { this.batchSize = batchSize; } //
    public int getLingerMs() { return lingerMs; } //
    public void setLingerMs(int lingerMs) { this.lingerMs = lingerMs; } //
    public String getGroupId() { return groupId; } //
    public void setGroupId(String groupId) { this.groupId = groupId; } //
    public String getAutoOffsetReset() { return autoOffsetReset; } //
    public void setAutoOffsetReset(String autoOffsetReset) { this.autoOffsetReset = autoOffsetReset; } //
    public int getConsumerConcurrency() { return consumerConcurrency; } //
    public void setConsumerConcurrency(int consumerConcurrency) { this.consumerConcurrency = consumerConcurrency; } //
    public Duration getTransactionalTimeout() { return transactionalTimeout; } //
    public void setTransactionalTimeout(Duration transactionalTimeout) { this.transactionalTimeout = transactionalTimeout; } //
    public boolean isEnableTransactions() { return enableTransactions; } //
    public void setEnableTransactions(boolean enableTransactions) { this.enableTransactions = enableTransactions; } //
    public Map<String, String> getProducer() { return producer; } //
    public void setProducer(Map<String, String> producer) { this.producer = producer; } //
    public Map<String, String> getConsumer() { return consumer; } //
    public void setConsumer(Map<String, String> consumer) { this.consumer = consumer; } //
    public String getProducerClientIdPrefix() { return producerClientIdPrefix; } //
    public void setProducerClientIdPrefix(String producerClientIdPrefix) { this.producerClientIdPrefix = producerClientIdPrefix; } //
    public Duration getProducerDeliveryTimeout() { return producerDeliveryTimeout; } //
    public void setProducerDeliveryTimeout(Duration producerDeliveryTimeout) { this.producerDeliveryTimeout = producerDeliveryTimeout; } //
    public Duration getProducerRequestTimeout() { return producerRequestTimeout; } //
    public void setProducerRequestTimeout(Duration producerRequestTimeout) { this.producerRequestTimeout = producerRequestTimeout; } //
    public String getCompressionType() { return compressionType; } //
    public void setCompressionType(String compressionType) { this.compressionType = compressionType; } //
    public String getConsumerClientIdPrefix() { return consumerClientIdPrefix; } //
    public void setConsumerClientIdPrefix(String consumerClientIdPrefix) { this.consumerClientIdPrefix = consumerClientIdPrefix; } //
    public boolean isEnableAutoCommit() { return enableAutoCommit; } //
    public void setEnableAutoCommit(boolean enableAutoCommit) { this.enableAutoCommit = enableAutoCommit; } //
    public Duration getSessionTimeout() { return sessionTimeout; } //
    public void setSessionTimeout(Duration sessionTimeout) { this.sessionTimeout = sessionTimeout; } //
    public Duration getHeartbeatInterval() { return heartbeatInterval; } //
    public void setHeartbeatInterval(Duration heartbeatInterval) { this.heartbeatInterval = heartbeatInterval; } //
    public Duration getMaxPollInterval() { return maxPollInterval; } //
    public void setMaxPollInterval(Duration maxPollInterval) { this.maxPollInterval = maxPollInterval; } //
    public int getMaxPollRecords() { return maxPollRecords; } //
    public void setMaxPollRecords(int maxPollRecords) { this.maxPollRecords = maxPollRecords; } //
    public int getFetchMinBytes() { return fetchMinBytes; } //
    public void setFetchMinBytes(int fetchMinBytes) { this.fetchMinBytes = fetchMinBytes; } //
    public Duration getFetchMaxWait() { return fetchMaxWait; } //
    public void setFetchMaxWait(Duration fetchMaxWait) { this.fetchMaxWait = fetchMaxWait; } //
    public String getIsolationLevel() { return isolationLevel; } //
    public void setIsolationLevel(String isolationLevel) { this.isolationLevel = isolationLevel; } //
    public DltProperties getDlt() { return dlt; } //
    public void setDlt(DltProperties dlt) { this.dlt = dlt; } //
}