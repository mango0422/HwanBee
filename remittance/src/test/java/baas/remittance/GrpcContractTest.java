package baas.remittance;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class GrpcContractTest {

    @BeforeAll
    public static void setUp() {
        // 초기화 작업이 필요한 경우 여기에 작성
    }

    @AfterAll
    public static void tearDown() {
        // 테스트 후 정리 작업이 필요한 경우 여기에 작성
    }

    // TODO: gRPC mock server (Armeria)와의 프로토콜 호환
    @Test
    public void GrpcContractTest_Withdraw(){

    }

    // TODO: gRPC mock server (Armeria)와의 프로토콜 호환
    @Test
    public void GrpcContractTest_Deposit(){

    }
}