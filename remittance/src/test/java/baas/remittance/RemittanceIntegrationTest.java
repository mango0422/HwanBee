package baas.remittance;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest
@Testcontainers
public class RemittanceIntegrationTest {

    // Example Testcontainers setup
    @Container
    @SuppressWarnings("resource")
    public static MySQLContainer<?> mySQLContainer = new MySQLContainer<>(DockerImageName.parse("mysql:8.0"))
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    @Container
    public static KafkaContainer kafkaContainer = new KafkaContainer("confluentinc/cp-kafka:latest");

    @Container
    @SuppressWarnings("resource")
    public static GenericContainer<?> redisContainer = new GenericContainer<>(DockerImageName.parse("redis:6-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void dynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mySQLContainer::getJdbcUrl);
        registry.add("spring.datasource.username", mySQLContainer::getUsername);
        registry.add("spring.datasource.password", mySQLContainer::getPassword);
        registry.add("spring.kafka.bootstrap-servers", kafkaContainer::getBootstrapServers);
        registry.add("spring.redis.host", redisContainer::getHost);
        registry.add("spring.redis.port", () -> redisContainer.getMappedPort(6379).toString());
    }

    @BeforeAll
    public static void setUp() {
        // 초기화 작업이 필요한 경우 여기에 작성
        // Note: Containers are already started by Testcontainers JUnit 5 extension before @BeforeAll
    }

    @AfterAll
    public static void tearDown() {
        // 테스트 후 정리 작업이 필요한 경우 여기에 작성
        // Note: Containers are automatically stopped by Testcontainers JUnit 5 extension after @AfterAll
    }

    // TODO: 이미 존재 – SUCCESS 까지
    @Test
    public void SagaSuccessFlowIT(){

    }

    // TODO: 출금 gRPC false → FAILED & 보상 시작
    @Test
    public void SagaWithdrawFailureIT(){

    }

    // TODO: 입금 실패 시 FAILED & 보상 시작
    @Test
    public void SagaDepositFailureIT(){

    }

    // TODO: withdraw OK → deposit fail → compensate → COMPENSATED
    @Test
    public void SagaCompensationSuccessIT(){

    }

    // TODO: @Transactional 프로듀서로 중복 전송/오프셋 스킵 없는지
    @Test
    public void KafkaExactlyOnceIT(){

    }

    // TODO: infra.kafka.dlt.enabled=false 일 때 back-off 횟수만큼 retry 되는지
    @Test
    public void KafkaDLTDisabledRetryIT(){

    }

    // TODO: 외부 Redis ↔ 연결 실패 시 RemittanceException.CacheOperationException
    @Test
    public void RedisConnectivityIT(){

    }
}