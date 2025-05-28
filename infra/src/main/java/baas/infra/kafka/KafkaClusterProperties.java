package baas.infra.kafka;

import baas.infra.kafka.config.KafkaConsumerConfig;
import baas.infra.kafka.config.KafkaProducerConfig;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>infra 모듈이 사용하는 Kafka 공통 설정을 보관하는 클래스입니다.</p>
 *
 * <p>이 클래스는 Spring Boot의 {@link ConfigurationProperties}를 사용하여 {@code infra.kafka} 접두사를 가진
 * 외부 설정(예: {@code application.yml}) 값을 바인딩합니다. Kafka 프로듀서와 컨슈머의 다양한 옵션을 중앙에서 관리하며,
 * 애플리케이션 전반의 Kafka 통신 방식을 표준화하고 일관성 있게 유지하는 데 도움을 줍니다.</p>
 *
 * <p>주요 설정 항목:</p>
 * <ul>
 * <li>Kafka 브로커 연결 정보 ({@link #bootstrapServers})</li>
 * <li>프로듀서 기본 설정 ({@link #acks}, {@link #retries}, {@link #batchSize}, {@link #lingerMs}, 등)</li>
 * <li>컨슈머 기본 설정 ({@link #groupId}, {@link #autoOffsetReset}, {@link #consumerConcurrency}, 등)</li>
 * <li>트랜잭션 관련 설정 ({@link #enableTransactions}, {@link #transactionalTimeout})</li>
 * <li>DLT (Dead Letter Topic) 관련 설정 ({@link #dlt})</li>
 * <li>DLT 비활성화 시 기본 재시도(back-off) 설정 ({@link #retryDisabled})</li>
 * <li>재시도 불가 예외 목록 ({@link #notRetryableExceptions})</li>
 * <li>추가적인 프로듀서/컨슈머 커스텀 옵션 ({@link #producer}, {@link #consumer})</li>
 * </ul>
 *
 * <p>이 클래스를 통해 애플리케이션의 Kafka 프로듀서 및 컨슈머의 다양한 동작을 외부 설정 파일에서 세밀하게 제어할 수 있습니다.</p>
 *
 * @see org.springframework.boot.context.properties.ConfigurationProperties
 * @see KafkaProducerConfig
 * @see KafkaConsumerConfig
 */
@Component
@Validated
@ConfigurationProperties(prefix = "infra.kafka")
public class KafkaClusterProperties {

    /**
     * DLT (Dead Letter Topic) 관련 설정을 포함하는 중첩된 프로퍼티 객체입니다.
     */
    @NestedConfigurationProperty
    private DltProperties dlt = new DltProperties();

    /**
     * DLT(Dead Letter Topic) 기능이 비활성화된 경우 적용될 기본 재시도(back-off) 설정을 담고 있는 객체입니다.
     */
    private final DisabledRetryProperties retryDisabled = new DisabledRetryProperties();

    /**
     * Kafka 메시지 처리 중 재시도해서는 안 되는 예외 클래스들의 FQCN(Fully Qualified Class Name) 목록입니다.
     */
    private List<String> notRetryableExceptions = new ArrayList<>();

    /**
     * Kafka 클러스터에 연결하기 위한 브로커 서버들의 목록입니다.
     */
    private List<String> bootstrapServers = List.of("localhost:9092");

    // Producer용 기본 옵션
    /** ... 이하 필드 주석은 생략 (상단과 동일, 필드와 메서드에 Javadoc 추가) ... */

    private String acks = "all";
    private int retries = 3;
    private int batchSize = 16384;
    private int lingerMs = 1;

    // Consumer용 기본 옵션
    private String groupId = "infra-default-group";
    private String autoOffsetReset = "earliest";
    private int consumerConcurrency = 1;

    private Duration transactionalTimeout = Duration.ofSeconds(60);
    private boolean enableTransactions = false;

    private Map<String, String> producer = new HashMap<>();
    private Map<String, String> consumer = new HashMap<>();

    // --- 추가된 Producer 속성 ---
    private String producerClientIdPrefix = "infra-producer";
    private Duration producerDeliveryTimeout = Duration.ofSeconds(120);
    private Duration producerRequestTimeout = Duration.ofSeconds(30);
    private String compressionType = "snappy";

    // --- 추가된 Consumer 속성 ---
    private String consumerClientIdPrefix = "infra-consumer";
    private boolean enableAutoCommit = false;
    private Duration sessionTimeout = Duration.ofSeconds(45);
    private Duration heartbeatInterval = Duration.ofSeconds(3);
    private Duration maxPollInterval = Duration.ofSeconds(300);
    private int maxPollRecords = 500;
    private int fetchMinBytes = 1;
    private Duration fetchMaxWait = Duration.ofMillis(500);
    private String isolationLevel = "read_uncommitted";

    /**
     * Kafka 컨슈머의 역직렬화 시 신뢰할 패키지/클래스의 FQCN 목록입니다.
     */
    private List<String> consumerTrustedPackages = new ArrayList<>(List.of(
            "baas.infra.kafka.model",
            "java.util",
            "java.lang",
            "java.time"
    ));

    // === Getter & Setter ===

    /**
     * DLT(Dead Letter Topic) 설정 정보를 반환합니다.
     * @return DLT 설정 객체
     */
    public DltProperties getDlt() { return dlt; }

    /**
     * DLT(Dead Letter Topic) 설정 정보를 설정합니다.
     * @param dlt DLT 설정 객체
     */
    public void setDlt(DltProperties dlt) { this.dlt = dlt; }

    /**
     * DLT 비활성화 시 재시도(back-off) 옵션을 반환합니다.
     * @return DLT 비활성화 시 재시도 설정 객체
     */
    public DisabledRetryProperties getRetryDisabled() { return retryDisabled; }

    /**
     * 재시도 불가 예외 목록을 반환합니다.
     * @return 재시도 불가 예외 FQCN 목록
     */
    public List<String> getNotRetryableExceptions() { return notRetryableExceptions; }

    /**
     * 재시도 불가 예외 목록을 설정합니다.
     * @param notRetryableExceptions 재시도 불가 예외 FQCN 목록
     */
    public void setNotRetryableExceptions(List<String> notRetryableExceptions) { this.notRetryableExceptions = notRetryableExceptions; }

    /**
     * Kafka 브로커 서버 목록을 반환합니다.
     * @return 브로커 주소 리스트
     */
    public List<String> getBootstrapServers() { return bootstrapServers; }

    /**
     * Kafka 브로커 서버 목록을 설정합니다.
     * @param bootstrapServers 브로커 주소 리스트
     */
    public void setBootstrapServers(List<String> bootstrapServers) { this.bootstrapServers = bootstrapServers; }

    /**
     * acks 설정값 반환  
     * @return acks 값  
     */
    public String getAcks() { return acks; }

    /**
     * acks 설정값 지정
     * @param acks acks 값
     */
    public void setAcks(String acks) { this.acks = acks; }

    /**
     * 프로듀서 재시도 횟수 반환
     * @return 재시도 횟수
     */
    public int getRetries() { return retries; }

    /**
     * 프로듀서 재시도 횟수 설정
     * @param retries 재시도 횟수
     */
    public void setRetries(int retries) { this.retries = retries; }

    /**
     * 프로듀서 배치 크기 반환
     * @return 배치 크기 (바이트)
     */
    public int getBatchSize() { return batchSize; }

    /**
     * 프로듀서 배치 크기 설정
     * @param batchSize 배치 크기
     */
    public void setBatchSize(int batchSize) { this.batchSize = batchSize; }

    /**
     * 프로듀서 linger.ms 반환
     * @return linger.ms 값
     */
    public int getLingerMs() { return lingerMs; }

    /**
     * 프로듀서 linger.ms 설정
     * @param lingerMs linger.ms 값
     */
    public void setLingerMs(int lingerMs) { this.lingerMs = lingerMs; }

    /**
     * 컨슈머 group.id 반환
     * @return group.id 값
     */
    public String getGroupId() { return groupId; }

    /**
     * 컨슈머 group.id 설정
     * @param groupId group.id 값
     */
    public void setGroupId(String groupId) { this.groupId = groupId; }

    /**
     * 컨슈머 auto.offset.reset 반환
     * @return auto.offset.reset 값
     */
    public String getAutoOffsetReset() { return autoOffsetReset; }

    /**
     * 컨슈머 auto.offset.reset 설정
     * @param autoOffsetReset auto.offset.reset 값
     */
    public void setAutoOffsetReset(String autoOffsetReset) { this.autoOffsetReset = autoOffsetReset; }

    /**
     * 컨슈머 동시성(concurrency) 반환
     * @return 동시성 값
     */
    public int getConsumerConcurrency() { return consumerConcurrency; }

    /**
     * 컨슈머 동시성(concurrency) 설정
     * @param consumerConcurrency 동시성 값
     */
    public void setConsumerConcurrency(int consumerConcurrency) { this.consumerConcurrency = consumerConcurrency; }

    /**
     * 트랜잭션 타임아웃 반환
     * @return 트랜잭션 타임아웃
     */
    public Duration getTransactionalTimeout() { return transactionalTimeout; }

    /**
     * 트랜잭션 타임아웃 설정
     * @param transactionalTimeout 트랜잭션 타임아웃
     */
    public void setTransactionalTimeout(Duration transactionalTimeout) { this.transactionalTimeout = transactionalTimeout; }

    /**
     * 트랜잭션 기능 활성화 여부 반환
     * @return 활성화 여부
     */
    public boolean isEnableTransactions() { return enableTransactions; }

    /**
     * 트랜잭션 기능 활성화 여부 설정
     * @param enableTransactions 활성화 여부
     */
    public void setEnableTransactions(boolean enableTransactions) { this.enableTransactions = enableTransactions; }

    /**
     * Producer 커스텀 설정 반환
     * @return producer 옵션 맵
     */
    public Map<String, String> getProducer() { return producer; }

    /**
     * Producer 커스텀 설정 지정
     * @param producer producer 옵션 맵
     */
    public void setProducer(Map<String, String> producer) { this.producer = producer; }

    /**
     * Consumer 커스텀 설정 반환
     * @return consumer 옵션 맵
     */
    public Map<String, String> getConsumer() { return consumer; }

    /**
     * Consumer 커스텀 설정 지정
     * @param consumer consumer 옵션 맵
     */
    public void setConsumer(Map<String, String> consumer) { this.consumer = consumer; }

    /**
     * 프로듀서 client.id prefix 반환
     * @return client id prefix
     */
    public String getProducerClientIdPrefix() { return producerClientIdPrefix; }

    /**
     * 프로듀서 client.id prefix 설정
     * @param producerClientIdPrefix client id prefix
     */
    public void setProducerClientIdPrefix(String producerClientIdPrefix) { this.producerClientIdPrefix = producerClientIdPrefix; }

    /**
     * 프로듀서 delivery timeout 반환
     * @return delivery timeout
     */
    public Duration getProducerDeliveryTimeout() { return producerDeliveryTimeout; }

    /**
     * 프로듀서 delivery timeout 설정
     * @param producerDeliveryTimeout delivery timeout
     */
    public void setProducerDeliveryTimeout(Duration producerDeliveryTimeout) { this.producerDeliveryTimeout = producerDeliveryTimeout; }

    /**
     * 프로듀서 request timeout 반환
     * @return request timeout
     */
    public Duration getProducerRequestTimeout() { return producerRequestTimeout; }

    /**
     * 프로듀서 request timeout 설정
     * @param producerRequestTimeout request timeout
     */
    public void setProducerRequestTimeout(Duration producerRequestTimeout) { this.producerRequestTimeout = producerRequestTimeout; }

    /**
     * 프로듀서 압축 타입 반환
     * @return 압축 타입
     */
    public String getCompressionType() { return compressionType; }

    /**
     * 프로듀서 압축 타입 설정
     * @param compressionType 압축 타입
     */
    public void setCompressionType(String compressionType) { this.compressionType = compressionType; }

    /**
     * 컨슈머 client.id prefix 반환
     * @return client id prefix
     */
    public String getConsumerClientIdPrefix() { return consumerClientIdPrefix; }

    /**
     * 컨슈머 client.id prefix 설정
     * @param consumerClientIdPrefix client id prefix
     */
    public void setConsumerClientIdPrefix(String consumerClientIdPrefix) { this.consumerClientIdPrefix = consumerClientIdPrefix; }

    /**
     * 컨슈머 auto commit 사용여부 반환
     * @return auto commit 사용여부
     */
    public boolean isEnableAutoCommit() { return enableAutoCommit; }

    /**
     * 컨슈머 auto commit 사용여부 설정
     * @param enableAutoCommit auto commit 사용여부
     */
    public void setEnableAutoCommit(boolean enableAutoCommit) { this.enableAutoCommit = enableAutoCommit; }

    /**
     * 컨슈머 세션 타임아웃 반환
     * @return 세션 타임아웃
     */
    public Duration getSessionTimeout() { return sessionTimeout; }

    /**
     * 컨슈머 세션 타임아웃 설정
     * @param sessionTimeout 세션 타임아웃
     */
    public void setSessionTimeout(Duration sessionTimeout) { this.sessionTimeout = sessionTimeout; }

    /**
     * 컨슈머 하트비트 간격 반환
     * @return 하트비트 간격
     */
    public Duration getHeartbeatInterval() { return heartbeatInterval; }

    /**
     * 컨슈머 하트비트 간격 설정
     * @param heartbeatInterval 하트비트 간격
     */
    public void setHeartbeatInterval(Duration heartbeatInterval) { this.heartbeatInterval = heartbeatInterval; }

    /**
     * 컨슈머 max.poll.interval 반환
     * @return max.poll.interval 값
     */
    public Duration getMaxPollInterval() { return maxPollInterval; }

    /**
     * 컨슈머 max.poll.interval 설정
     * @param maxPollInterval max.poll.interval 값
     */
    public void setMaxPollInterval(Duration maxPollInterval) { this.maxPollInterval = maxPollInterval; }

    /**
     * 컨슈머 max.poll.records 반환
     * @return max.poll.records 값
     */
    public int getMaxPollRecords() { return maxPollRecords; }

    /**
     * 컨슈머 max.poll.records 설정
     * @param maxPollRecords max.poll.records 값
     */
    public void setMaxPollRecords(int maxPollRecords) { this.maxPollRecords = maxPollRecords; }

    /**
     * 컨슈머 fetch.min.bytes 반환
     * @return fetch.min.bytes 값
     */
    public int getFetchMinBytes() { return fetchMinBytes; }

    /**
     * 컨슈머 fetch.min.bytes 설정
     * @param fetchMinBytes fetch.min.bytes 값
     */
    public void setFetchMinBytes(int fetchMinBytes) { this.fetchMinBytes = fetchMinBytes; }

    /**
     * 컨슈머 fetch.max.wait 반환
     * @return fetch.max.wait 값
     */
    public Duration getFetchMaxWait() { return fetchMaxWait; }

    /**
     * 컨슈머 fetch.max.wait 설정
     * @param fetchMaxWait fetch.max.wait 값
     */
    public void setFetchMaxWait(Duration fetchMaxWait) { this.fetchMaxWait = fetchMaxWait; }

    /**
     * 컨슈머 isolation.level 반환
     * @return isolation.level 값
     */
    public String getIsolationLevel() { return isolationLevel; }

    /**
     * 컨슈머 isolation.level 설정
     * @param isolationLevel isolation.level 값
     */
    public void setIsolationLevel(String isolationLevel) { this.isolationLevel = isolationLevel; }

    /**
     * 컨슈머 신뢰 패키지 목록 반환
     * @return 신뢰 패키지 리스트
     */
    public List<String> getConsumerTrustedPackages() { return consumerTrustedPackages; }

    /**
     * 컨슈머 신뢰 패키지 목록 설정
     * @param consumerTrustedPackages 신뢰 패키지 리스트
     */
    public void setConsumerTrustedPackages(List<String> consumerTrustedPackages) { this.consumerTrustedPackages = consumerTrustedPackages; }

    /**
     * 현재 설정된 프로퍼티들을 기반으로 Kafka 프로듀서 설정을 빌드하여 {@code Map} 형태로 반환합니다.
     * 이 메소드는 {@link KafkaProducerConfig}에서 프로듀서 팩토리를 생성할 때 사용됩니다.
     * 동적으로 생성되는 {@code client.id}와 {@code transactional.id} (트랜잭션 활성화 시)를 포함합니다.
     * 멱등성(idempotence)은 트랜잭션이 활성화되거나, {@code acks}가 "all"이거나 {@code retries}가 0보다 클 경우 자동으로 활성화됩니다.
     *
     * @return Kafka 프로듀서 설정을 담은 {@code Map<String, Object>} 객체. 이 맵은 Kafka의 {@link ProducerConfig}에서 정의된 상수들을 키로 사용합니다.
     */
    public Map<String, Object> buildProducerConfigs() {
        Map<String, Object> m = new HashMap<>();
        m.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, String.join(",", bootstrapServers));
        m.put(ProducerConfig.ACKS_CONFIG, acks);
        m.put(ProducerConfig.RETRIES_CONFIG, retries);
        m.put(ProducerConfig.BATCH_SIZE_CONFIG, batchSize);
        m.put(ProducerConfig.LINGER_MS_CONFIG, lingerMs);
        m.put(ProducerConfig.CLIENT_ID_CONFIG, producerClientIdPrefix + "-" + System.nanoTime());
        m.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, (int) producerDeliveryTimeout.toMillis());
        m.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, (int) producerRequestTimeout.toMillis());
        m.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, compressionType);

        if (enableTransactions) {
            m.put(ProducerConfig.TRANSACTIONAL_ID_CONFIG, producerClientIdPrefix + "-tx-" + System.nanoTime());
            m.put(ProducerConfig.TRANSACTION_TIMEOUT_CONFIG, (int) transactionalTimeout.toMillis());
            m.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        } else {
            if ("all".equalsIgnoreCase(acks) || this.retries > 0) {
                m.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
            }
        }
        m.putAll(producer);
        return m;
    }

    /**
     * 현재 설정된 프로퍼티들을 기반으로 Kafka 컨슈머 설정을 빌드하여 {@code Map} 형태로 반환합니다.
     * 이 메소드는 {@link KafkaConsumerConfig}에서 컨슈머 팩토리를 생성할 때 사용됩니다.
     *
     * @return Kafka 컨슈머 설정을 담은 {@code Map<String, Object>} 객체. 이 맵은 Kafka의 {@link ConsumerConfig}에서 정의된 상수들을 키로 사용합니다.
     */
    public Map<String, Object> buildConsumerConfigs() {
        Map<String, Object> m = new HashMap<>();
        m.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, String.join(",", bootstrapServers));
        m.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        m.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, autoOffsetReset);
        m.put(ConsumerConfig.CLIENT_ID_CONFIG, consumerClientIdPrefix + "-" + System.nanoTime());
        m.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, enableAutoCommit);
        m.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, (int) sessionTimeout.toMillis());
        m.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, (int) heartbeatInterval.toMillis());
        m.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, (int) maxPollInterval.toMillis());
        m.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, maxPollRecords);
        m.put(ConsumerConfig.FETCH_MIN_BYTES_CONFIG, fetchMinBytes);
        m.put(ConsumerConfig.FETCH_MAX_WAIT_MS_CONFIG, (int) fetchMaxWait.toMillis());

        if (enableTransactions) {
            m.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG, "read_committed");
        } else {
            m.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG, isolationLevel);
        }
        m.putAll(consumer);
        return m;
    }

    /**
     * DLT (Dead Letter Topic) 구성을 위한 세부 프로퍼티를 정의하는 내부 정적 클래스입니다.
     */
    public static class DltProperties {
        private boolean enabled = false;
        private String topicSuffix = ".DLT";
        private int numPartitions = 1;
        private short replicationFactor = 3;
        private long retryAttempts = 3L;
        private long retryIntervalMs = 1000L;

        /**
         * DLT 활성화 여부 반환
         * @return 활성화 여부
         */
        public boolean isEnabled() { return enabled; }

        /**
         * DLT 활성화 여부 설정
         * @param enabled 활성화 여부
         */
        public void setEnabled(boolean enabled) { this.enabled = enabled; }

        /**
         * DLT 토픽 접미사 반환
         * @return 토픽 접미사
         */
        public String getTopicSuffix() { return topicSuffix; }

        /**
         * DLT 토픽 접미사 설정
         * @param topicSuffix 토픽 접미사
         */
        public void setTopicSuffix(String topicSuffix) { this.topicSuffix = topicSuffix; }

        /**
         * DLT 토픽 파티션 수 반환
         * @return 파티션 수
         */
        public int getNumPartitions() { return numPartitions; }

        /**
         * DLT 토픽 파티션 수 설정
         * @param numPartitions 파티션 수
         */
        public void setNumPartitions(int numPartitions) { this.numPartitions = numPartitions; }

        /**
         * DLT 토픽 replication factor 반환
         * @return replication factor
         */
        public short getReplicationFactor() { return replicationFactor; }

        /**
         * DLT 토픽 replication factor 설정
         * @param replicationFactor replication factor
         */
        public void setReplicationFactor(short replicationFactor) { this.replicationFactor = replicationFactor; }

        /**
         * DLT로 전송 전 재시도 횟수 반환
         * @return 재시도 횟수
         */
        public long getRetryAttempts() { return retryAttempts; }

        /**
         * DLT로 전송 전 재시도 횟수 설정
         * @param retryAttempts 재시도 횟수
         */
        public void setRetryAttempts(long retryAttempts) { this.retryAttempts = retryAttempts; }

        /**
         * DLT 재시도 간격 반환
         * @return 재시도 간격 (ms)
         */
        public long getRetryIntervalMs() { return retryIntervalMs; }

        /**
         * DLT 재시도 간격 설정
         * @param retryIntervalMs 재시도 간격 (ms)
         */
        public void setRetryIntervalMs(long retryIntervalMs) { this.retryIntervalMs = retryIntervalMs; }
    }

    /**
     * DLT(Dead Letter Topic) 기능이 비활성화된 상태에서 적용할 기본 BackOff(고정 간격 재시도) 파라미터를 정의하는 내부 정적 클래스입니다.
     */
    public static class DisabledRetryProperties {
        private long attempts = 2;
        private long intervalMs = Duration.ofSeconds(1).toMillis();

        /**
         * 재시도 횟수 반환
         * @return 재시도 횟수
         */
        public long getAttempts() { return attempts; }

        /**
         * 재시도 횟수 설정
         * @param attempts 재시도 횟수
         */
        public void setAttempts(long attempts) { this.attempts = attempts; }

        /**
         * 재시도 간격 반환
         * @return 재시도 간격 (ms)
         */
        public long getIntervalMs() { return intervalMs; }

        /**
         * 재시도 간격 설정
         * @param intervalMs 재시도 간격 (ms)
         */
        public void setIntervalMs(long intervalMs) { this.intervalMs = intervalMs; }
    }
}
