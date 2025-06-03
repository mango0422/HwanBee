package baas.remittance;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class RemittanceE2ETest {

    @BeforeAll
    public static void setUp() {
        // 초기화 작업이 필요한 경우 여기에 작성
    }

    @AfterAll
    public static void tearDown() {
        // 테스트 후 정리 작업이 필요한 경우 여기에 작성
    }

    // TODO: /api/remittance POST → 최종 SUCCESS, 응답 201
    @Test
    public void HttpRemitEndpointE2E(){

    }

    // TODO: 동일 payload 두 번 호출 → 두 번째 409
    @Test
    public void DuplicateHttpCallE2E(){

    }

    // TODO: Gatling/JMeter 로 50 TPS 수준 *멱등성* & Kafka lag 확인
    @Test
    public void LoadTestBasic(){

    }
}