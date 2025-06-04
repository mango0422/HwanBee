package baas.remittance;

import baas.remittance.repository.RemittanceTransactionRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@DataJpaTest
public class RemittanceRepositoryTest {

    @BeforeAll
    public static void setUp() {
        // 초기화 작업이 필요한 경우 여기에 작성
    }

    @AfterAll
    public static void tearDown() {
        // 테스트 후 정리 작업이 필요한 경우 여기에 작성
    }

    @Autowired
    private RemittanceTransactionRepository repository;

    // TODO: 기본 CRUD + @Builder default 값 확인
    @Test
    public void RemittanceTransactionRepositoryTest(){

    }
}