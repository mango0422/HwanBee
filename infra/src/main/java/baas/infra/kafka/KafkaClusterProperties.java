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
     * DLT 기능 활성화 여부, 토픽 접미사, 파티션 수, 복제 계수, 재시도 횟수 및 간격 등을 설정합니다.
     */
    @NestedConfigurationProperty
    private DltProperties dlt = new DltProperties();

    /**
     * DLT(Dead Letter Topic) 기능이 비활성화된 경우 적용될 기본 재시도(back-off) 설정을 담고 있는 객체입니다.
     * 이 설정은 최종적으로 소비 실패 시 DLT로 보내지 않고, 자체적으로 몇 번의 재시도를 수행할지를 결정합니다.
     */
    private final DisabledRetryProperties retryDisabled = new DisabledRetryProperties();

    /**
     * Kafka 메시지 처리 중 재시도해서는 안 되는 예외 클래스들의 FQCN(Fully Qualified Class Name) 목록입니다.
     * 여기에 명시된 예외가 발생하면, 설정된 재시도 로직을 건너뛰고 즉시 DLT 처리 또는 폐기 로직이 수행됩니다.
     * YAML 등의 외부 설정 파일을 통해 동적으로 추가할 수 있습니다.
     */
    private List<String> notRetryableExceptions = new ArrayList<>();

    /**
     * Kafka 클러스터에 연결하기 위한 브로커 서버들의 목록입니다.
     * 쉼표(,)로 구분하여 "호스트:포트" 형식으로 여러 서버를 지정할 수 있습니다. (예: "kafka1:9092,kafka2:9092")
     * 기본값은 "localhost:9092"입니다.
     */
    private List<String> bootstrapServers = List.of("localhost:9092");

    // Producer용 기본 옵션
    /**
     * 프로듀서가 메시지를 전송할 때 리더 브로커로부터 받아야 하는 확인(acknowledgment)의 수준을 정의합니다.
     * <ul>
     * <li>"all" 또는 "-1": 리더가 모든 ISR(In-Sync Replicas)로부터 데이터 복제 확인을 받은 후 응답합니다. 가장 높은 내구성을 보장하지만, 지연 시간이 길어질 수 있습니다.</li>
     * <li>"1": 리더가 로컬 로그에 메시지를 기록한 후 즉시 응답합니다. ISR 복제 여부는 기다리지 않습니다.</li>
     * <li>"0": 프로듀서가 브로커로부터 어떠한 확인도 기다리지 않고 메시지를 전송합니다. 가장 낮은 지연 시간을 가지지만, 메시지 유실 가능성이 있습니다.</li>
     * </ul>
     * 기본값은 "all"입니다.
     * @see org.apache.kafka.clients.producer.ProducerConfig#ACKS_CONFIG
     */
    private String acks = "all";
    /**
     * 메시지 전송 실패 시 프로듀서가 자동으로 재시도하는 최대 횟수입니다.
     * 일시적인 네트워크 오류 등으로 인한 전송 실패에 대응하기 위해 사용됩니다.
     * 기본값은 3회입니다.
     * @see org.apache.kafka.clients.producer.ProducerConfig#RETRIES_CONFIG
     */
    private int retries = 3;
    /**
     * 프로듀서가 한 번에 여러 메시지를 묶어 보낼 때 사용하는 배치의 최대 크기(바이트 단위)입니다.
     * 이 값을 늘리면 처리량은 향상될 수 있지만, 개별 메시지의 지연 시간은 증가할 수 있습니다.
     * 기본값은 16384 (16KB)입니다.
     * @see org.apache.kafka.clients.producer.ProducerConfig#BATCH_SIZE_CONFIG
     */
    private int batchSize = 16384;
    /**
     * 프로듀서가 배치를 브로커로 보내기 전에, 추가적인 메시지가 배치에 채워지기를 기다리는 최대 시간(밀리초)입니다.
     * {@code batch.size}에 도달하지 않더라도 이 시간이 지나면 배치를 전송합니다.
     * 0으로 설정하면 지연 없이 즉시 전송을 시도하며, 높은 값은 처리량을 늘릴 수 있지만 지연 시간을 증가시킵니다.
     * 기본값은 1ms입니다.
     * @see org.apache.kafka.clients.producer.ProducerConfig#LINGER_MS_CONFIG
     */
    private int lingerMs = 1;

    // Consumer용 기본 옵션
    /**
     * 컨슈머가 속할 그룹의 ID입니다. 동일한 그룹 ID를 가진 컨슈머들은 특정 토픽의 파티션들을 나누어 소비합니다.
     * 각 메시지는 그룹 내 하나의 컨슈머에 의해서만 처리됩니다.
     * 기본값은 "infra-default-group"입니다.
     * @see org.apache.kafka.clients.consumer.ConsumerConfig#GROUP_ID_CONFIG
     */
    private String groupId = "infra-default-group";
    /**
     * Kafka에 초기 오프셋이 없거나 현재 오프셋이 더 이상 존재하지 않을 때 (예: 데이터 삭제로 인해)
     * 컨슈머가 어떤 위치에서부터 메시지를 읽기 시작할지를 결정합니다.
     * <ul>
     * <li>"earliest": 가장 오래된, 즉 사용 가능한 가장 낮은 오프셋부터 읽기 시작합니다.</li>
     * <li>"latest": 가장 최근의, 즉 사용 가능한 가장 높은 오프셋부터 읽기 시작합니다. (새로운 메시지만 소비)</li>
     * <li>"none": 토픽에 대한 이전 오프셋을 찾을 수 없는 경우 예외를 발생시킵니다.</li>
     * </ul>
     * 기본값은 "earliest"입니다.
     * @see org.apache.kafka.clients.consumer.ConsumerConfig#AUTO_OFFSET_RESET_CONFIG
     */
    private String autoOffsetReset = "earliest";
    /**
     * 단일 Kafka 리스너 컨테이너 내에서 동시에 실행될 컨슈머 스레드의 수입니다.
     * 기본값은 1입니다. 이 값을 늘리면 단일 리스너 인스턴스 내에서 병렬 처리가 가능해져 처리량을 높일 수 있습니다.
     * <b>주의:</b> 토픽의 파티션 수보다 많은 동시성을 설정하더라도, 실제 활성화되는 컨슈머 스레드 수는
     * 해당 컨슈머 그룹에 할당된 파티션 수를 초과할 수 없습니다. 예를 들어, 토픽에 3개의 파티션이 있고
     * {@code consumerConcurrency}가 5로 설정되어 있다면, 최대 3개의 스레드만 활성화되어 메시지를 소비합니다.
     */
    private int consumerConcurrency = 1;

    /**
     * Kafka 프로듀서가 트랜잭션을 사용할 때의 타임아웃 기간입니다.
     * 프로듀서가 트랜잭션을 시작한 후, 이 시간 내에 커밋 또는 중단하지 않으면 브로커에 의해 트랜잭션이 중단됩니다.
     * 기본값은 60초입니다.
     * @see org.apache.kafka.clients.producer.ProducerConfig#TRANSACTION_TIMEOUT_CONFIG
     */
    private Duration transactionalTimeout = Duration.ofSeconds(60);
    /**
     * Kafka 프로듀서의 트랜잭션 기능을 활성화할지 여부를 결정합니다.
     * {@code true}로 설정하면, 프로듀서는 원자적(atomic)으로 여러 메시지를 여러 파티션에 걸쳐 발행할 수 있습니다 (Exactly Once Semantics).
     * 트랜잭션을 사용하려면 {@code transactional.id}가 설정되어야 하며, {@code enable.idempotence}도 자동으로 활성화됩니다.
     * 기본값은 {@code false}입니다.
     */
    private boolean enableTransactions = false;

    /**
     * Kafka 프로듀서에 적용할 추가적인 커스텀 Kafka 옵션들입니다.
     * Spring Kafka나 이 설정 클래스에서 직접적으로 지원하지 않는 Kafka 프로듀서 설정을 키-값 형태로 지정할 수 있습니다.
     * 여기에 설정된 값들은 {@link #buildProducerConfigs()} 메소드를 통해 생성되는 프로듀서 설정 맵에 포함됩니다.
     * 예: {@code "max.in.flight.requests.per.connection: 1"}
     */
    private Map<String, String> producer = new HashMap<>();
    /**
     * Kafka 컨슈머에 적용할 추가적인 커스텀 Kafka 옵션들입니다.
     * Spring Kafka나 이 설정 클래스에서 직접적으로 지원하지 않는 Kafka 컨슈머 설정을 키-값 형태로 지정할 수 있습니다.
     * 여기에 설정된 값들은 {@link #buildConsumerConfigs()} 메소드를 통해 생성되는 컨슈머 설정 맵에 포함됩니다.
     * 예: {@code "security.protocol: SASL_SSL"}
     */
    private Map<String, String> consumer = new HashMap<>();


    // --- 추가된 Producer 속성 ---
    /**
     * 프로듀서 클라이언트 ID의 접두사입니다.
     * 실제 클라이언트 ID는 "접두사-System.nanoTime()" 형식으로 각 프로듀서 인스턴스마다 동적으로 생성되어
     * Kafka 브로커 및 모니터링 시스템에서 해당 프로듀서를 고유하게 식별하는 데 사용됩니다.
     * 예: "infra-producer-1234567890"
     * @see org.apache.kafka.clients.producer.ProducerConfig#CLIENT_ID_CONFIG
     */
    private String producerClientIdPrefix = "infra-producer";
    /**
     * 프로듀서의 메시지 전송에 대한 전체 타임아웃(밀리초 단위)입니다.
     * 이 설정은 Kafka ProducerConfig의 {@code delivery.timeout.ms}에 해당합니다.
     * 프로듀서가 {@code send()}를 호출한 시점부터 브로커로부터 확인(ack)을 받거나 재시도가 모두 실패하여
     * 최종적으로 성공 또는 실패가 결정될 때까지의 최대 허용 시간입니다. 이 시간 내에 완료되지 않으면 전송은 실패로 간주됩니다.
     * 이 값은 {@code request.timeout.ms}와 {@code linger.ms}의 합보다 커야 합니다.
     * 기본값은 120초입니다.
     * @see org.apache.kafka.clients.producer.ProducerConfig#DELIVERY_TIMEOUT_MS_CONFIG
     */
    private Duration producerDeliveryTimeout = Duration.ofSeconds(120);
    /**
     * 프로듀서가 Kafka 브로커로 요청을 보낸 후 응답을 기다리는 최대 시간(밀리초 단위)입니다.
     * 이 설정은 Kafka ProducerConfig의 {@code request.timeout.ms}에 해당합니다.
     * 이 시간 내에 응답을 받지 못하면, 프로듀서는 요청이 실패했다고 간주하고 재시도 로직(활성화된 경우)을 수행할 수 있습니다.
     * 기본값은 30초입니다.
     * @see org.apache.kafka.clients.producer.ProducerConfig#REQUEST_TIMEOUT_MS_CONFIG
     */
    private Duration producerRequestTimeout = Duration.ofSeconds(30);
    /**
     * 프로듀서가 전송하는 메시지의 압축 타입입니다.
     * 이 설정은 Kafka ProducerConfig의 {@code compression.type}에 해당합니다.
     * 압축을 사용하면 네트워크 대역폭 사용량을 줄이고 디스크 공간을 절약할 수 있지만, CPU 사용량이 증가합니다.
     * 사용 가능한 값: "none", "gzip", "snappy", "lz4", "zstd".
     * "snappy"는 CPU 사용량과 압축률 간의 좋은 균형을 제공하여 널리 사용됩니다.
     * 기본값은 "snappy"입니다.
     * @see org.apache.kafka.clients.producer.ProducerConfig#COMPRESSION_TYPE_CONFIG
     */
    private String compressionType = "snappy";

    // --- 추가된 Consumer 속성 ---
    /**
     * 컨슈머 클라이언트 ID의 접두사입니다.
     * 실제 클라이언트 ID는 "접두사-System.nanoTime()" 형식으로 각 컨슈머 인스턴스마다 동적으로 생성되어
     * Kafka 브로커 및 모니터링 시스템에서 해당 컨슈머를 고유하게 식별하는 데 사용됩니다.
     * 예: "infra-consumer-1234567890"
     * @see org.apache.kafka.clients.consumer.ConsumerConfig#CLIENT_ID_CONFIG
     */
    private String consumerClientIdPrefix = "infra-consumer";
    /**
     * 컨슈머의 오프셋 자동 커밋 활성화 여부입니다.
     * 이 설정은 Kafka ConsumerConfig의 {@code enable.auto.commit}에 해당합니다.
     * {@code true}로 설정하면, 컨슈머는 주기적으로 ({@code auto.commit.interval.ms} 간격으로) 자신이 가져간 메시지의 오프셋을 자동으로 커밋합니다.
     * {@code false}로 설정 시, 개발자가 {@code @KafkaListener} 등에서 메시지 처리 후 명시적으로 오프셋을 커밋해야 합니다 (예: {@code Acknowledgment.acknowledge()}).
     * 수동 커밋은 메시지 처리의 정확성을 더 잘 보장할 수 있습니다.
     * 기본값은 {@code false}입니다.
     * @see org.apache.kafka.clients.consumer.ConsumerConfig#ENABLE_AUTO_COMMIT_CONFIG
     */
    private boolean enableAutoCommit = false;
    /**
     * 컨슈머 세션 타임아웃(밀리초 단위)입니다.
     * 이 설정은 Kafka ConsumerConfig의 {@code session.timeout.ms}에 해당합니다.
     * 이 시간 동안 컨슈머로부터 하트비트(heartbeat)가 수신되지 않으면, 브로커는 해당 컨슈머가 비정상적으로 종료되었다고 간주하고
     * 해당 컨슈머가 속한 그룹의 리밸런싱(rebalancing)을 시작하여 다른 컨슈머에게 파티션을 재할당합니다.
     * 이 값은 {@code heartbeat.interval.ms}보다 커야 하며, 일반적으로 {@code heartbeat.interval.ms}의 3배 이상으로 설정합니다.
     * 기본값은 45초입니다.
     * @see org.apache.kafka.clients.consumer.ConsumerConfig#SESSION_TIMEOUT_MS_CONFIG
     */
    private Duration sessionTimeout = Duration.ofSeconds(45);
    /**
     * 컨슈머가 자신이 살아있음을 알리기 위해 Kafka 브로커(그룹 코디네이터)에게 보내는 하트비트(heartbeat)의 간격(밀리초 단위)입니다.
     * 이 설정은 Kafka ConsumerConfig의 {@code heartbeat.interval.ms}에 해당합니다.
     * 하트비트는 컨슈머가 활성 상태이며 메시지를 처리하고 있음을 나타냅니다.
     * 이 값은 {@code session.timeout.ms} 값보다 낮아야 하며, 일반적으로 {@code session.timeout.ms}의 1/3 수준으로 설정하는 것이 권장됩니다.
     * 기본값은 10초입니다.
     * @see org.apache.kafka.clients.consumer.ConsumerConfig#HEARTBEAT_INTERVAL_MS_CONFIG
     */
    private Duration heartbeatInterval = Duration.ofSeconds(10);
    /**
     * 컨슈머의 {@code poll()} 메소드 호출 간격의 최대 허용 시간(밀리초 단위)입니다.
     * 이 설정은 Kafka ConsumerConfig의 {@code max.poll.interval.ms}에 해당합니다.
     * 컨슈머가 메시지를 가져오기 위해 {@code poll()}을 호출한 후, 다음 {@code poll()} 호출이 이 시간 내에 이루어지지 않으면
     * 브로커는 해당 컨슈머가 멈췄거나 응답이 없는 것으로 간주하고 그룹에서 제외시킨 후 리밸런싱을 트리거합니다.
     * 이 값은 메시지 처리 시간에 따라 적절히 조정해야 합니다. 메시지 처리 로직이 오래 걸린다면 이 값을 늘려야 합니다.
     * 기본값은 300초(5분)입니다.
     * @see org.apache.kafka.clients.consumer.ConsumerConfig#MAX_POLL_INTERVAL_MS_CONFIG
     */
    private Duration maxPollInterval = Duration.ofSeconds(300);
    /**
     * 컨슈머가 단일 {@code poll()} 호출에서 반환받는 최대 레코드(메시지) 수입니다.
     * 이 설정은 Kafka ConsumerConfig의 {@code max.poll.records}에 해당합니다.
     * 이 값을 통해 한 번에 처리할 메시지 양을 조절하여 메모리 사용량과 처리 지연 시간 간의 균형을 맞출 수 있습니다.
     * 기본값은 500개입니다.
     * @see org.apache.kafka.clients.consumer.ConsumerConfig#MAX_POLL_RECORDS_CONFIG
     */
    private int maxPollRecords = 500;
    /**
     * 컨슈머가 브로커로부터 데이터를 가져올 때 요청하는 최소 데이터 크기(바이트 단위)입니다.
     * 이 설정은 Kafka ConsumerConfig의 {@code fetch.min.bytes}에 해당합니다. (정확한 프로퍼티명은 {@code fetch.min.bytes})
     * 브로커는 이 크기만큼의 데이터가 쌓이거나 {@code fetch.max.wait.ms} 시간이 경과할 때까지 컨슈머의 요청에 대한 응답을 지연시킵니다.
     * 이를 통해 불필요한 작은 요청들을 줄여 브로커의 부하를 낮추고 처리량을 향상시킬 수 있습니다.
     * 기본값은 1바이트입니다 (즉시 응답).
     * @see org.apache.kafka.clients.consumer.ConsumerConfig#FETCH_MIN_BYTES_CONFIG
     */
    private int fetchMinBytes = 1; // Note: Correct Kafka property is ConsumerConfig.FETCH_MIN_BYTES_CONFIG
    /**
     * 컨슈머가 {@code fetch.min.bytes} 만큼의 데이터가 쌓일 때까지 브로커에서 대기하는 최대 시간(밀리초 단위)입니다.
     * 이 설정은 Kafka ConsumerConfig의 {@code fetch.max.wait.ms}에 해당합니다. (정확한 프로퍼티명은 {@code fetch.max.wait.ms})
     * 이 시간이 경과하면, {@code fetch.min.bytes}에 도달하지 못했더라도 브로커는 현재까지 수집된 데이터를 컨슈머에게 반환합니다.
     * 기본값은 500밀리초입니다.
     * @see org.apache.kafka.clients.consumer.ConsumerConfig#FETCH_MAX_WAIT_MS_CONFIG
     */
    private Duration fetchMaxWait = Duration.ofMillis(500); // Note: Correct Kafka property is ConsumerConfig.FETCH_MAX_WAIT_MS_CONFIG
    /**
     * 컨슈머의 격리 수준(isolation level)을 설정합니다.
     * 이 설정은 Kafka ConsumerConfig의 {@code isolation.level}에 해당하며, 트랜잭션 메시지를 소비할 때 중요합니다.
     * <ul>
     * <li>"read_committed": 트랜잭션으로 커밋된 메시지만 읽습니다. 진행 중이거나 중단된 트랜잭션의 메시지는 읽지 않습니다.
     * 이 옵션을 사용하면 컨슈머는 "더티 리드(dirty read)"를 방지할 수 있습니다.</li>
     * <li>"read_uncommitted": 모든 메시지를 읽습니다. 여기에는 커밋되지 않은 메시지, 롤백된 메시지 등 모든 메시지가 포함됩니다. 기본값입니다.</li>
     * </ul>
     * {@link #enableTransactions}가 {@code true}로 설정된 프로듀서가 보낸 메시지를 올바르게 처리하려면 "read_committed"로 설정하는 것이 일반적입니다.
     * 기본값은 "read_uncommitted"입니다.
     * @see org.apache.kafka.clients.consumer.ConsumerConfig#ISOLATION_LEVEL_CONFIG
     */
    private String isolationLevel = "read_uncommitted";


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

        // 동적 client.id 생성
        m.put(ProducerConfig.CLIENT_ID_CONFIG, producerClientIdPrefix + "-" + System.nanoTime());
        m.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, (int) producerDeliveryTimeout.toMillis());
        m.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, (int) producerRequestTimeout.toMillis());
        m.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, compressionType);

        if (enableTransactions) {
            // 트랜잭션 사용 시, transactional.id는 프로듀서 인스턴스별로 고유해야 함
            m.put(ProducerConfig.TRANSACTIONAL_ID_CONFIG, producerClientIdPrefix + "-tx-" + System.nanoTime());
            m.put(ProducerConfig.TRANSACTION_TIMEOUT_CONFIG, (int) transactionalTimeout.toMillis());
            m.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true); // 트랜잭션은 멱등성을 요구 (acks=all, retries>0, max.in.flight.requests.per.connection=1 또는 5(0.11.0.0+))
        } else {
            // 트랜잭션을 사용하지 않더라도, acks="all" 또는 retries > 0 인 경우 멱등성 활성화는 좋은 관행
            if ("all".equalsIgnoreCase(acks) || this.retries > 0) {
                m.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
            }
        }
        // 사용자가 정의한 추가 프로듀서 옵션 적용
        m.putAll(producer);
        return m;
    }

    /**
     * 현재 설정된 프로퍼티들을 기반으로 Kafka 컨슈머 설정을 빌드하여 {@code Map} 형태로 반환합니다.
     * 이 메소드는 {@link KafkaConsumerConfig}에서 컨슈머 팩토리를 생성할 때 사용됩니다.
     * {@link JsonDeserializer#TRUSTED_PACKAGES}에는 {@code baas.infra.kafka.model}, {@code java.util}, {@code java.lang}, {@code java.time}이 기본으로 포함되어,
     * 해당 패키지의 클래스들은 JSON 역직렬화 시 신뢰할 수 있는 타입으로 간주됩니다.
     * {@link JsonDeserializer#USE_TYPE_INFO_HEADERS}는 {@code false}로 설정되어, 메시지에 타입 헤더를 사용하지 않고,
     * 주로 리스너 메소드의 파라미터 타입을 통해 역직렬화 대상 클래스를 결정하도록 권장합니다.
     * 동적으로 생성되는 {@code client.id}를 포함합니다.
     * 트랜잭션이 활성화된 프로듀서가 보낸 메시지를 읽기 위해 {@code isolation.level}은 "read_committed"로 설정될 수 있습니다 (만약 {@code enableTransactions}가 true인 경우).
     *
     * @return Kafka 컨슈머 설정을 담은 {@code Map<String, Object>} 객체. 이 맵은 Kafka의 {@link ConsumerConfig}에서 정의된 상수들을 키로 사용합니다.
     */
    public Map<String, Object> buildConsumerConfigs() {
        Map<String, Object> m = new HashMap<>();
        m.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, String.join(",", bootstrapServers));
        m.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        m.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, autoOffsetReset);

        // 동적 client.id 생성
        m.put(ConsumerConfig.CLIENT_ID_CONFIG, consumerClientIdPrefix + "-" + System.nanoTime());
        m.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, enableAutoCommit);
        m.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, (int) sessionTimeout.toMillis());
        m.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, (int) heartbeatInterval.toMillis());
        m.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, (int) maxPollInterval.toMillis());
        m.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, maxPollRecords);
        m.put(ConsumerConfig.FETCH_MIN_BYTES_CONFIG, fetchMinBytes);
        m.put(ConsumerConfig.FETCH_MAX_WAIT_MS_CONFIG, (int) fetchMaxWait.toMillis());

        // enableTransactions는 프로듀서 설정이지만, 컨슈머의 isolation.level에 영향을 줄 수 있음
        // 만약 프로듀서가 트랜잭션을 사용한다면, 컨슈머는 read_committed로 설정하여 커밋된 데이터만 읽는 것이 일반적
        if (enableTransactions) { // 프로듀서 트랜잭션 활성화 시 컨슈머도 이를 고려
            m.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG, "read_committed");
        } else {
            m.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG, isolationLevel); // 사용자가 명시한 isolationLevel 사용
        }

        // 사용자가 정의한 추가 컨슈머 옵션 적용
        m.putAll(consumer);
        return m;
    }

    /**
      * Kafka 컨슈머의 역직렬화 시 신뢰할 패키지/클래스의 FQCN 목록입니다.
      * 기본값은 "baas.infra.kafka.model", "java.util", "java.lang", "java.time"입니다.
      * 보안을 위해 반드시 DTO가 포함된 애플리케이션 전용 패키지로 오버라이드하는 것이 강력히 권장됩니다.
      * 모든 패키지(\*)를 신뢰 대상으로 지정하면 보안 위험이 있으니 주의하세요.
      * 이 목록은 Kafka 컨슈머의 JsonDeserializer 설정 시 사용됩니다.
      */
    private List<String> consumerTrustedPackages = new ArrayList<>(List.of(
            "baas.infra.kafka.model", // For CompensatableEvent etc. [cite: 61]
            "java.util",
            "java.lang",
            "java.time"
    ));

    // === Getter & Setter ===

    /**
     * DLT (Dead Letter Topic) 관련 설정을 반환합니다.
     * @return {@link DltProperties} DLT 설정 객체
     */
    public DltProperties getDlt() { return dlt; }

    /**
     * DLT (Dead Letter Topic) 관련 설정을 지정합니다.
     * @param dlt DLT 설정 객체 ({@link DltProperties})
     */
    public void setDlt(DltProperties dlt) { this.dlt = dlt; }

    /**
     * DLT 기능이 비활성화되었을 때 적용될 기본 재시도(back-off) 설정을 반환합니다.
     * @return {@link DisabledRetryProperties} DLT 비활성화 시 재시도 설정 객체
     */
    public DisabledRetryProperties getRetryDisabled() { return retryDisabled; }
    // No setter for retryDisabled as it's final and initialized in place.

    /**
     * 코드를 직접 수정하지 않고 YAML 등 외부 설정을 통해 동적으로 추가할,
     * Kafka 메시지 처리 중 재시도해서는 안 되는 예외 클래스들의 FQCN(Fully Qualified Class Name) 목록을 반환합니다.
     * @return 재시도 불가 예외 FQCN 목록 ({@code List<String>})
     */
    public List<String> getNotRetryableExceptions() { return notRetryableExceptions; }
    /**
     * 재시도해서는 안 되는 예외 클래스들의 FQCN 목록을 설정합니다.
     * @param notRetryableExceptions 재시도 불가 예외 FQCN 목록 ({@code List<String>})
     */
    public void setNotRetryableExceptions(List<String> notRetryableExceptions) { this.notRetryableExceptions = notRetryableExceptions; }

    /**
     * Kafka 클러스터에 연결하기 위한 브로커 서버 목록을 반환합니다.
     * @return 브로커 서버 목록 ({@code List<String>}, 예: "kafka1:9092,kafka2:9092")
     */
    public List<String> getBootstrapServers() { return bootstrapServers; }
    /**
     * Kafka 클러스터에 연결하기 위한 브로커 서버 목록을 설정합니다.
     * @param bootstrapServers 브로커 서버 목록 ({@code List<String>})
     */
    public void setBootstrapServers(List<String> bootstrapServers) { this.bootstrapServers = bootstrapServers; }

    /**
     * 프로듀서의 메시지 전송 확인(acknowledgment) 수준을 반환합니다.
     * @return 확인 수준 문자열 (예: "all", "1", "0")
     */
    public String getAcks() { return acks; }
    /**
     * 프로듀서의 메시지 전송 확인(acknowledgment) 수준을 설정합니다.
     * @param acks 확인 수준 문자열 (예: "all", "1", "0")
     */
    public void setAcks(String acks) { this.acks = acks; }

    /**
     * 메시지 전송 실패 시 프로듀서의 자동 재시도 횟수를 반환합니다.
     * @return 재시도 횟수 (int)
     */
    public int getRetries() { return retries; }
    /**
     * 메시지 전송 실패 시 프로듀서의 자동 재시도 횟수를 설정합니다.
     * @param retries 재시도 횟수 (int)
     */
    public void setRetries(int retries) { this.retries = retries; }

    /**
     * 프로듀서가 한 번에 보낼 수 있는 데이터의 배치 크기(바이트 단위)를 반환합니다.
     * @return 배치 크기 (int)
     */
    public int getBatchSize() { return batchSize; }
    /**
     * 프로듀서가 한 번에 보낼 수 있는 데이터의 배치 크기(바이트 단위)를 설정합니다.
     * @param batchSize 배치 크기 (int)
     */
    public void setBatchSize(int batchSize) { this.batchSize = batchSize; }

    /**
     * 프로듀서가 배치를 브로커로 보내기 전에 추가적인 메시지를 기다리는 최대 시간(밀리초)을 반환합니다.
     * @return linger 시간 (밀리초, int)
     */
    public int getLingerMs() { return lingerMs; }
    /**
     * 프로듀서가 배치를 브로커로 보내기 전에 추가적인 메시지를 기다리는 최대 시간(밀리초)을 설정합니다.
     * @param lingerMs linger 시간 (밀리초, int)
     */
    public void setLingerMs(int lingerMs) { this.lingerMs = lingerMs; }

    /**
     * 컨슈머가 속할 그룹의 ID를 반환합니다.
     * @return 컨슈머 그룹 ID (String)
     */
    public String getGroupId() { return groupId; }
    /**
     * 컨슈머가 속할 그룹의 ID를 설정합니다.
     * @param groupId 컨슈머 그룹 ID (String)
     */
    public void setGroupId(String groupId) { this.groupId = groupId; }

    /**
     * 초기 오프셋이 없거나 현재 오프셋이 더 이상 존재하지 않을 때 컨슈머가 시작할 위치를 반환합니다.
     * @return 초기 오프셋 위치 (String, 예: "earliest", "latest")
     */
    public String getAutoOffsetReset() { return autoOffsetReset; }
    /**
     * 초기 오프셋이 없거나 현재 오프셋이 더 이상 존재하지 않을 때 컨슈머가 시작할 위치를 설정합니다.
     * @param autoOffsetReset 초기 오프셋 위치 (String, 예: "earliest", "latest")
     */
    public void setAutoOffsetReset(String autoOffsetReset) { this.autoOffsetReset = autoOffsetReset; }

    /**
     * 단일 Kafka 리스너 컨테이너에서 사용할 컨슈머 스레드의 동시 실행 개수를 반환합니다.
     * @return 컨슈머 동시성 수 (int)
     */
    public int getConsumerConcurrency() { return consumerConcurrency; }
    /**
     * 단일 Kafka 리스너 컨테이너에서 사용할 컨슈머 스레드의 동시 실행 개수를 설정합니다.
     * @param consumerConcurrency 컨슈머 동시성 수 (int)
     */
    public void setConsumerConcurrency(int consumerConcurrency) { this.consumerConcurrency = consumerConcurrency; }

    /**
     * Kafka 프로듀서가 트랜잭션을 사용할 때의 타임아웃 기간을 반환합니다.
     * @return 트랜잭션 타임아웃 기간 ({@link Duration})
     */
    public Duration getTransactionalTimeout() { return transactionalTimeout; }
    /**
     * Kafka 프로듀서가 트랜잭션을 사용할 때의 타임아웃 기간을 설정합니다.
     * @param transactionalTimeout 트랜잭션 타임아웃 기간 ({@link Duration})
     */
    public void setTransactionalTimeout(Duration transactionalTimeout) { this.transactionalTimeout = transactionalTimeout; }

    /**
     * Kafka 프로듀서의 트랜잭션 기능 활성화 여부를 반환합니다.
     * @return 트랜잭션 활성화 시 {@code true}, 그렇지 않으면 {@code false}
     */
    public boolean isEnableTransactions() { return enableTransactions; }
    /**
     * Kafka 프로듀서의 트랜잭션 기능 활성화 여부를 설정합니다.
     * @param enableTransactions 트랜잭션 활성화 시 {@code true}, 그렇지 않으면 {@code false}
     */
    public void setEnableTransactions(boolean enableTransactions) { this.enableTransactions = enableTransactions; }

    /**
     * 프로듀서에 적용할 추가적인 커스텀 Kafka 옵션 맵을 반환합니다.
     * @return 프로듀서 커스텀 옵션 맵 ({@code Map<String, String>})
     */
    public Map<String, String> getProducer() { return producer; }
    /**
     * 프로듀서에 적용할 추가적인 커스텀 Kafka 옵션 맵을 설정합니다.
     * @param producer 프로듀서 커스텀 옵션 맵 ({@code Map<String, String>})
     */
    public void setProducer(Map<String, String> producer) { this.producer = producer; }

    /**
     * 컨슈머에 적용할 추가적인 커스텀 Kafka 옵션 맵을 반환합니다.
     * @return 컨슈머 커스텀 옵션 맵 ({@code Map<String, String>})
     */
    public Map<String, String> getConsumer() { return consumer; }
    /**
     * 컨슈머에 적용할 추가적인 커스텀 Kafka 옵션 맵을 설정합니다.
     * @param consumer 컨슈머 커스텀 옵션 맵 ({@code Map<String, String>})
     */
    public void setConsumer(Map<String, String> consumer) { this.consumer = consumer; }

    /**
     * 프로듀서 클라이언트 ID의 접두사를 반환합니다. 실제 클라이언트 ID는 "접두사-System.nanoTime()" 형식으로 생성됩니다.
     * @return 프로듀서 클라이언트 ID 접두사 (String)
     */
    public String getProducerClientIdPrefix() { return producerClientIdPrefix; }
    /**
     * 프로듀서 클라이언트 ID의 접두사를 설정합니다.
     * @param producerClientIdPrefix 프로듀서 클라이언트 ID 접두사 (String)
     */
    public void setProducerClientIdPrefix(String producerClientIdPrefix) { this.producerClientIdPrefix = producerClientIdPrefix; }

    /**
     * 프로듀서의 메시지 전송에 대한 전체 타임아웃(Kafka ProducerConfig의 `delivery.timeout.ms`)을 반환합니다.
     * @return 메시지 전송 전체 타임아웃 ({@link Duration})
     */
    public Duration getProducerDeliveryTimeout() { return producerDeliveryTimeout; }
    /**
     * 프로듀서의 메시지 전송에 대한 전체 타임아웃을 설정합니다.
     * @param producerDeliveryTimeout 메시지 전송 전체 타임아웃 ({@link Duration})
     */
    public void setProducerDeliveryTimeout(Duration producerDeliveryTimeout) { this.producerDeliveryTimeout = producerDeliveryTimeout; }

    /**
     * 프로듀서가 Kafka 브로커로 요청을 보낸 후 응답을 기다리는 최대 시간(Kafka ProducerConfig의 `request.timeout.ms`)을 반환합니다.
     * @return 요청 타임아웃 ({@link Duration})
     */
    public Duration getProducerRequestTimeout() { return producerRequestTimeout; }
    /**
     * 프로듀서가 Kafka 브로커로 요청을 보낸 후 응답을 기다리는 최대 시간을 설정합니다.
     * @param producerRequestTimeout 요청 타임아웃 ({@link Duration})
     */
    public void setProducerRequestTimeout(Duration producerRequestTimeout) { this.producerRequestTimeout = producerRequestTimeout; }

    /**
     * 프로듀서가 전송하는 메시지의 압축 타입(Kafka ProducerConfig의 `compression.type`)을 반환합니다.
     * @return 압축 타입 문자열 (예: "snappy", "gzip", "none")
     */
    public String getCompressionType() { return compressionType; }
    /**
     * 프로듀서가 전송하는 메시지의 압축 타입을 설정합니다.
     * @param compressionType 압축 타입 문자열 (예: "snappy", "gzip", "none")
     */
    public void setCompressionType(String compressionType) { this.compressionType = compressionType; }

    /**
     * 컨슈머 클라이언트 ID의 접두사를 반환합니다. 실제 클라이언트 ID는 "접두사-System.nanoTime()" 형식으로 생성됩니다.
     * @return 컨슈머 클라이언트 ID 접두사 (String)
     */
    public String getConsumerClientIdPrefix() { return consumerClientIdPrefix; }
    /**
     * 컨슈머 클라이언트 ID의 접두사를 설정합니다.
     * @param consumerClientIdPrefix 컨슈머 클라이언트 ID 접두사 (String)
     */
    public void setConsumerClientIdPrefix(String consumerClientIdPrefix) { this.consumerClientIdPrefix = consumerClientIdPrefix; }

    /**
     * 컨슈머의 오프셋 자동 커밋 활성화 여부(Kafka ConsumerConfig의 `enable.auto.commit`)를 반환합니다.
     * @return 자동 커밋 활성화 시 {@code true}, 수동 커밋 시 {@code false}
     */
    public boolean isEnableAutoCommit() { return enableAutoCommit; }
    /**
     * 컨슈머의 오프셋 자동 커밋 활성화 여부를 설정합니다.
     * @param enableAutoCommit 자동 커밋 활성화 시 {@code true}, 수동 커밋 시 {@code false}
     */
    public void setEnableAutoCommit(boolean enableAutoCommit) { this.enableAutoCommit = enableAutoCommit; }

    /**
     * 컨슈머 세션 타임아웃(Kafka ConsumerConfig의 `session.timeout.ms`)을 반환합니다.
     * @return 세션 타임아웃 ({@link Duration})
     */
    public Duration getSessionTimeout() { return sessionTimeout; }
    /**
     * 컨슈머 세션 타임아웃을 설정합니다.
     * @param sessionTimeout 세션 타임아웃 ({@link Duration})
     */
    public void setSessionTimeout(Duration sessionTimeout) { this.sessionTimeout = sessionTimeout; }

    /**
     * 컨슈머 하트비트 간격(Kafka ConsumerConfig의 `heartbeat.interval.ms`)을 반환합니다.
     * @return 하트비트 간격 ({@link Duration})
     */
    public Duration getHeartbeatInterval() { return heartbeatInterval; }
    /**
     * 컨슈머 하트비트 간격을 설정합니다.
     * @param heartbeatInterval 하트비트 간격 ({@link Duration})
     */
    public void setHeartbeatInterval(Duration heartbeatInterval) { this.heartbeatInterval = heartbeatInterval; }

    /**
     * 컨슈머의 `poll()` 메소드 호출 간격의 최대 허용 시간(Kafka ConsumerConfig의 `max.poll.interval.ms`)을 반환합니다.
     * @return 최대 `poll()` 호출 간격 ({@link Duration})
     */
    public Duration getMaxPollInterval() { return maxPollInterval; }
    /**
     * 컨슈머의 `poll()` 메소드 호출 간격의 최대 허용 시간을 설정합니다.
     * @param maxPollInterval 최대 `poll()` 호출 간격 ({@link Duration})
     */
    public void setMaxPollInterval(Duration maxPollInterval) { this.maxPollInterval = maxPollInterval; }

    /**
     * 컨슈머가 단일 `poll()` 호출에서 반환받는 최대 레코드 수(Kafka ConsumerConfig의 `max.poll.records`)를 반환합니다.
     * @return 최대 레코드 수 (int)
     */
    public int getMaxPollRecords() { return maxPollRecords; }
    /**
     * 컨슈머가 단일 `poll()` 호출에서 반환받는 최대 레코드 수를 설정합니다.
     * @param maxPollRecords 최대 레코드 수 (int)
     */
    public void setMaxPollRecords(int maxPollRecords) { this.maxPollRecords = maxPollRecords; }

    /**
     * 컨슈머가 브로커로부터 데이터를 가져올 때 요청하는 최소 데이터 크기(바이트 단위, Kafka ConsumerConfig의 `Workspace.min.bytes`)를 반환합니다.
     * @return 최소 fetch 바이트 크기 (int)
     */
    public int getFetchMinBytes() { return fetchMinBytes; }
    /**
     * 컨슈머가 브로커로부터 데이터를 가져올 때 요청하는 최소 데이터 크기를 설정합니다.
     * @param fetchMinBytes 최소 fetch 바이트 크기 (int)
     */
    public void setFetchMinBytes(int fetchMinBytes) { this.fetchMinBytes = fetchMinBytes; }

    /**
     * 컨슈머가 `Workspace.min.bytes` 만큼의 데이터가 쌓일 때까지 브로커에서 대기하는 최대 시간(밀리초 단위, Kafka ConsumerConfig의 `Workspace.max.wait.ms`)을 반환합니다.
     * @return 최대 fetch 대기 시간 ({@link Duration})
     */
    public Duration getFetchMaxWait() { return fetchMaxWait; }
    /**
     * 컨슈머가 `Workspace.min.bytes` 만큼의 데이터가 쌓일 때까지 브로커에서 대기하는 최대 시간을 설정합니다.
     * @param fetchMaxWait 최대 fetch 대기 시간 ({@link Duration})
     */
    public void setFetchMaxWait(Duration fetchMaxWait) { this.fetchMaxWait = fetchMaxWait; }

    /**
     * 컨슈머의 격리 수준(Kafka ConsumerConfig의 `isolation.level`)을 반환합니다.
     * @return 격리 수준 문자열 (예: "read_committed", "read_uncommitted")
     */
    public String getIsolationLevel() { return isolationLevel; }
    /**
     * 컨슈머의 격리 수준을 설정합니다.
     * @param isolationLevel 격리 수준 문자열 (예: "read_committed", "read_uncommitted")
     */
    public void setIsolationLevel(String isolationLevel) { this.isolationLevel = isolationLevel; }


    /**
     * DLT (Dead Letter Topic) 구성을 위한 세부 프로퍼티를 정의하는 내부 정적 클래스입니다.
     * 이 클래스의 인스턴스는 {@link KafkaClusterProperties#dlt} 필드를 통해 접근 가능합니다.
     */
    public static class DltProperties {
        /**
         * DLT(Dead Letter Topic) 기능을 전역적으로 활성화할지 여부를 결정합니다.
         * {@code true}로 설정되면, 메시지 처리 실패 시 지정된 재시도 횟수 이후에 해당 메시지를 DLT로 전송합니다.
         * 기본값은 {@code false}입니다.
         */
        private boolean enabled = false;
        /**
         * 원본 토픽 이름에 추가될 DLT 토픽의 접미사입니다.
         * 예를 들어, 원본 토픽 이름이 "order-topic"이고 이 접미사가 ".DLT"이면,
         * DLT 토픽 이름은 "order-topic.DLT"가 됩니다.
         * 기본값은 ".DLT"입니다.
         */
        private String topicSuffix = ".DLT";
        /**
         * DLT로 사용될 토픽이 Kafka AdminClient에 의해 자동으로 생성될 경우의 기본 파티션 수입니다.
         * DLT 토픽이 이미 존재하면 이 설정은 무시됩니다.
         * 기본값은 1입니다.
         */
        private int numPartitions = 1;
        /**
         * DLT로 사용될 토픽이 Kafka AdminClient에 의해 자동으로 생성될 경우의 기본 복제 계수(Replication Factor)입니다.
         * 운영 환경에서는 브로커의 가용성을 고려하여 일반적으로 2 또는 3으로 설정합니다. (브로커 수 이상으로 설정 불가)
         * DLT 토픽이 이미 존재하면 이 설정은 무시됩니다.
         * 기본값은 1입니다. (단일 노드 Kafka 환경에 적합)
         */
        private short replicationFactor = 1;
        /**
         * 메시지 처리 실패 시 DLT로 전송하기 전까지 시도할 최대 횟수입니다.
         * 이 횟수는 최초 시도를 포함한 총 시도 횟수입니다.
         * 예를 들어, 값이 3이면 최초 시도 1번 + 재시도 2번 = 총 3번 시도 후 DLT로 전송됩니다.
         * 0 또는 1로 설정하면 재시도 없이 즉시 DLT로 전송됩니다 (최초 시도 후 실패 시).
         * 기본값은 3L입니다.
         */
        private long retryAttempts = 3L; // 최초 시도 포함
        /**
         * 재시도 간의 대기 시간(밀리초 단위)입니다.
         * {@link org.springframework.util.backoff.FixedBackOff} 정책에 따라 고정된 간격으로 재시도합니다.
         * 기본값은 1000L (1초)입니다.
         */
        private long retryIntervalMs = 1000L;

        /**
         * DLT(Dead Letter Topic) 기능의 활성화 여부를 반환합니다.
         * @return DLT 기능이 활성화되어 있으면 {@code true}, 그렇지 않으면 {@code false}.
         */
        public boolean isEnabled() { return enabled; }
        /**
         * DLT(Dead Letter Topic) 기능의 활성화 여부를 설정합니다.
         * @param enabled DLT 기능을 활성화하려면 {@code true}, 비활성화하려면 {@code false}.
         */
        public void setEnabled(boolean enabled) { this.enabled = enabled; }

        /**
         * DLT 토픽 이름에 사용될 접미사를 반환합니다.
         * @return DLT 토픽 접미사 문자열.
         */
        public String getTopicSuffix() { return topicSuffix; }
        /**
         * DLT 토픽 이름에 사용될 접미사를 설정합니다.
         * @param topicSuffix DLT 토픽 접미사로 사용할 문자열.
         */
        public void setTopicSuffix(String topicSuffix) { this.topicSuffix = topicSuffix; }

        /**
         * 자동 생성될 DLT 토픽의 기본 파티션 수를 반환합니다.
         * @return DLT 토픽의 기본 파티션 수.
         */
        public int getNumPartitions() { return numPartitions; }
        /**
         * 자동 생성될 DLT 토픽의 기본 파티션 수를 설정합니다.
         * @param numPartitions DLT 토픽의 기본 파티션 수.
         */
        public void setNumPartitions(int numPartitions) { this.numPartitions = numPartitions; }

        /**
         * 자동 생성될 DLT 토픽의 기본 복제 계수를 반환합니다.
         * @return DLT 토픽의 기본 복제 계수.
         */
        public short getReplicationFactor() { return replicationFactor; }
        /**
         * 자동 생성될 DLT 토픽의 기본 복제 계수를 설정합니다.
         * @param replicationFactor DLT 토픽의 기본 복제 계수.
         */
        public void setReplicationFactor(short replicationFactor) { this.replicationFactor = replicationFactor; }

        /**
         * 메시지 처리 실패 시 DLT로 전송하기 전까지의 최대 재시도 횟수를 반환합니다.
         * 이 값은 최초 시도를 포함한 총 시도 횟수입니다.
         * @return 최대 재시도 횟수.
         */
        public long getRetryAttempts() { return retryAttempts; }
        /**
         * 메시지 처리 실패 시 DLT로 전송하기 전까지의 최대 재시도 횟수를 설정합니다.
         * 최초 시도를 포함한 총 시도 횟수여야 합니다.
         * @param retryAttempts 최대 재시도 횟수.
         */
        public void setRetryAttempts(long retryAttempts) { this.retryAttempts = retryAttempts; }

        /**
         * 재시도 간의 대기 시간(밀리초 단위)을 반환합니다.
         * @return 재시도 간 대기 시간(밀리초).
         */
        public long getRetryIntervalMs() { return retryIntervalMs; }
        /**
         * 재시도 간의 대기 시간(밀리초 단위)을 설정합니다.
         * @param retryIntervalMs 재시도 간 대기 시간(밀리초).
         */
        public void setRetryIntervalMs(long retryIntervalMs) { this.retryIntervalMs = retryIntervalMs; }
    }

    /**
     * <p><b>DLT(Dead Letter Topic) 기능이 비활성화된 상태</b>에서, infra 모듈이 적용할
     * 기본 BackOff(고정 간격 재시도) 파라미터를 정의하는 내부 정적 클래스입니다.</p>
     * <p>이 설정은 {@link KafkaConsumerConfig}에서 DLT가 꺼져 있을 때 사용되는
     * {@link org.springframework.kafka.listener.DefaultErrorHandler}의 재시도 동작을 구성합니다.</p>
     * <p>{@code attempts} 값을 0으로 설정하면 BackOff(재시도) 기능이 비활성화되어,
     * 오류 발생 시 즉시 리커버러(주로 오류 로깅 및 폐기)가 호출됩니다.</p>
     */
    public static class DisabledRetryProperties {
        /**
         * DLT 기능이 비활성화되었을 때의 기본 재시도 횟수입니다.
         * 이 값은 최초 시도를 포함한 총 시도 횟수를 의미합니다.
         * 예를 들어, 값이 2이면 최초 시도 1번 + 재시도 1번 = 총 2번 시도 후,
         * 설정된 리커버러(예: {@link baas.infra.kafka.exception.ConsumerErrorHandler})가 호출됩니다.
         * 0으로 설정하면 재시도 없이 즉시 리커버러가 호출됩니다 (BackOff 비활성화).
         * 1로 설정하면 최초 시도 후 실패 시 즉시 리커버러가 호출됩니다 (재시도 없음).
         * 기본값은 2 (최초 시도 + 1회 재시도)입니다.
         */
        private long attempts = 2; // 최초 시도 포함
        /**
         * DLT 기능이 비활성화되었을 때의 재시도 간 간격(밀리초 단위)입니다.
         * {@link org.springframework.util.backoff.FixedBackOff} 정책에 사용됩니다.
         * 기본값은 1000L (1초)입니다.
         */
        private long intervalMs = Duration.ofSeconds(1).toMillis();

        /**
         * DLT 비활성화 시 적용될 기본 재시도 횟수를 반환합니다. (최초 시도 포함)
         * 0이면 BackOff(재시도) 기능이 비활성화됩니다.
         * @return 기본 재시도 횟수.
         */
        public long getAttempts() { return attempts; }
        /**
         * DLT 비활성화 시 적용될 기본 재시도 횟수를 설정합니다. (최초 시도 포함)
         * @param attempts 기본 재시도 횟수. 0으로 설정 시 BackOff 비활성화.
         */
        public void setAttempts(long attempts) { this.attempts = attempts; }

        /**
         * DLT 비활성화 시 적용될 기본 재시도 간격(밀리초)을 반환합니다.
         * @return 기본 재시도 간격(밀리초).
         */
        public long getIntervalMs() { return intervalMs; }
        /**
         * DLT 비활성화 시 적용될 기본 재시도 간격(밀리초)을 설정합니다.
         * @param intervalMs 기본 재시도 간격(밀리초).
         */
        public void setIntervalMs(long intervalMs) { this.intervalMs = intervalMs; }
    }

    /**
     * Kafka 컨슈머의 역직렬화 시 신뢰할 패키지/클래스의 FQCN 목록을 반환합니다.
     * 기본값은 "baas.infra.kafka.model", "java.util", "java.lang", "java.time"입니다.
     * 보안을 위해 DTO가 포함된 애플리케이션 전용 패키지로 오버라이드하는 것이 권장됩니다.
     * @return 신뢰할 패키지/클래스의 FQCN 목록
     */
    public List<String> getConsumerTrustedPackages() {
        return consumerTrustedPackages;
    }

    /**
     * Kafka 컨슈머의 역직렬화 시 신뢰할 패키지/클래스의 FQCN 목록을 설정합니다.
     * @param consumerTrustedPackages 신뢰할 패키지/클래스의 FQCN 목록
     */
    public void setConsumerTrustedPackages(List<String> consumerTrustedPackages) {
        this.consumerTrustedPackages = consumerTrustedPackages;
    }
}