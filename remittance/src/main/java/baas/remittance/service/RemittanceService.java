package baas.remittance.service;

import baas.remittance.dto.RemittanceRequestDto;
import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.repository.RemittanceTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RemittanceService {

    private final RemittanceTransactionRepository repository;

    /** 송금 요청 생성 */
    @Transactional
    public RemittanceTransaction createTransaction(RemittanceRequestDto request) {
        RemittanceTransaction tx = RemittanceTransaction.builder()
                .transactionId(request.transactionId())
                .fromAccountNumber(request.fromAccountNumber())
                .toAccountNumber(request.toAccountNumber())
                .amount(request.amount())
                .currency(request.currency())
                .description(request.description())
                .authType(request.authType())
                .authVerified(request.authVerified())
                .build();
        return repository.save(tx);
    }

    /** 출금 서버 응답 수신 시 처리 */
    @Transactional
    public void updateWithdrawalInfo(String transactionId, String withdrawalId) {
        RemittanceTransaction tx = repository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + transactionId));
        tx.updateWithdrawal(withdrawalId);
    }

    /** 입금 서버 응답 수신 시 처리 */
    @Transactional
    public void updateDepositInfo(String transactionId, String depositId) {
        RemittanceTransaction tx = repository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + transactionId));
        tx.updateDeposit(depositId);
    }

    /** 실패 처리 */
    @Transactional
    public void markAsFailed(String transactionId, String errorMessage) {
        RemittanceTransaction tx = repository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + transactionId));
        tx.markAsFailed(errorMessage);
    }
}
