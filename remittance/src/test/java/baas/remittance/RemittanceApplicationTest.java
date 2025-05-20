package baas.remittance;

import baas.remittance.dto.RemittanceRequestDto;
import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.entity.RemittanceStatus;
import baas.remittance.repository.RemittanceTransactionRepository;
import baas.remittance.service.RemittanceService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RemittanceApplicationTest {

    @Autowired
    private RemittanceService remittanceService;

    @Autowired
    private RemittanceTransactionRepository repository;

    @BeforeAll
    static void setup(@Autowired RemittanceTransactionRepository repository) {
        // 테스트 시작 전 한 번만 전체 삭제
        repository.deleteAll();
    }

    @AfterAll
    static void teardown(@Autowired RemittanceTransactionRepository repository) {
        // 전체 테스트 완료 후 전체 삭제
        repository.deleteAll();
    }

    private static String txId;
    private static String successTxId;

    @Test
    @Order(1)
    void testCreateTransaction_andPersist() {
        // UUID 생성
        txId = UUID.randomUUID().toString();

        // 1) 서비스 호출
        RemittanceRequestDto req = RemittanceRequestDto.builder()
                .transactionId(txId)
                .fromAccountNumber("A001")
                .toAccountNumber("B001")
                .amount(5000L)
                .currency("KRW")
                .description("integration test")
                .authType("PIN")
                .authVerified(true)
                .build();

        RemittanceTransaction saved = remittanceService.createTransaction(req);

        // 2) DB 직접 조회 및 검증
        var foundOpt = repository.findById(txId);
        assertThat(foundOpt).isPresent();

        RemittanceTransaction found = foundOpt.get();
        assertThat(found.getTransactionId()).isEqualTo(txId);
        assertThat(found.getAmount()).isEqualTo(5000L);
        assertThat(found.getStatus()).isEqualTo(RemittanceStatus.PENDING);
    }

    @Test
    @Order(2)
    void testUpdateAndFailurePaths() {
        // 준비: 1번 테스트에서 만든 txId 사용
        assertThat(repository.findById(txId)).isPresent();

        // 출금 업데이트
        remittanceService.updateWithdrawalInfo(txId, "wd-100");
        var afterWithdraw = repository.findById(txId).get();
        assertThat(afterWithdraw.getStatus()).isEqualTo(RemittanceStatus.WITHDRAWN);

        // 입금 업데이트
        remittanceService.updateDepositInfo(txId, "dp-100");
        var afterDeposit = repository.findById(txId).get();
        assertThat(afterDeposit.getStatus()).isEqualTo(RemittanceStatus.DEPOSITED);

        // 실패 처리
        remittanceService.markAsFailed(txId, "네트워크 오류");
        var afterFail = repository.findById(txId).get();
        assertThat(afterFail.getStatus()).isEqualTo(RemittanceStatus.FAILED);
        assertThat(afterFail.getErrorMessage()).isEqualTo("네트워크 오류");
    }

    @Test
    @Order(3)
    void testUpdateAndSuccessPaths() {
        // 새로운 트랜잭션 생성
        successTxId = UUID.randomUUID().toString();
        RemittanceRequestDto req2 = RemittanceRequestDto.builder()
                .transactionId(successTxId)
                .fromAccountNumber("X001")
                .toAccountNumber("Y001")
                .amount(10000L)
                .currency("KRW")
                .description("success path")
                .authType("OTP")
                .authVerified(true)
                .build();
        remittanceService.createTransaction(req2);

        // 출금 업데이트 → 상태 WITHDRAWN
        remittanceService.updateWithdrawalInfo(successTxId, "wd-200");
        var w = repository.findById(successTxId).get();
        assertThat(w.getStatus()).isEqualTo(RemittanceStatus.WITHDRAWN);

        // 입금 업데이트 → 상태 DEPOSITED (정상 완료 시뮬레이션)
        remittanceService.updateDepositInfo(successTxId, "dp-200");
        var d = repository.findById(successTxId).get();
        assertThat(d.getStatus()).isEqualTo(RemittanceStatus.DEPOSITED);
        assertThat(d.getErrorMessage()).isNull();  // 실패 메시지 없음
    }
}
