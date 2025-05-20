package baas.remittance.service;

import baas.remittance.dto.RemittanceRequestDto;
import baas.remittance.entity.AuthType;
import baas.remittance.entity.Currency;
import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.repository.RemittanceTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
@Transactional   // 클래스 전체에 걸기
public class RemittanceService {

    private final RemittanceTransactionRepository repository;

    /** 송금 요청 생성 */
    public RemittanceTransaction createTransaction(RemittanceRequestDto request) {
        RemittanceTransaction tx = RemittanceTransaction.builder()
                .transactionId(request.transactionId())
                .fromAccountNumber(request.fromAccountNumber())
                .toAccountNumber(request.toAccountNumber())
                .amount(BigDecimal.valueOf(request.amount()))
                .currency(Currency.valueOf(request.currency()))
                .description(request.description())
                .authType(AuthType.valueOf(request.authType()))
                .authVerified(request.authVerified())
                .build();
        return repository.save(tx);
    }

    /** 공통 find & update 헬퍼 (트랜잭션 안에서 호출됨) */
    private void updateTransaction(String transactionId,
                                   Consumer<RemittanceTransaction> updater) {
        RemittanceTransaction tx = repository.findById(transactionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Transaction not found: " + transactionId));
        updater.accept(tx);
    }

    /** 출금 서버 응답 수신 시 처리 */
    public void updateWithdrawalInfo(String transactionId, String withdrawalId) {
        updateTransaction(transactionId, tx -> tx.updateWithdrawal(withdrawalId));
    }

    /** 입금 서버 응답 수신 시 처리 */
    public void updateDepositInfo(String transactionId, String depositId) {
        updateTransaction(transactionId, tx -> tx.updateDeposit(depositId));
    }

    /** 실패 처리 */
    public void markAsFailed(String transactionId, String errorMessage) {
        updateTransaction(transactionId, tx -> tx.markAsFailed(errorMessage));
    }
}
