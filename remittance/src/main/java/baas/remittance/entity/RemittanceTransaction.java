package baas.remittance.entity;

import baas.common.domain.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "remittance_transactions")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RemittanceTransaction extends BaseTimeEntity {
    @Id
    private String transactionId;

    @Column(nullable = false)
    private String externalTransactionId;

    @Column(nullable = false)
    private String fromAccountNumber;

    @Column(nullable = false)
    private String toAccountNumber;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private RemittanceStatus status = RemittanceStatus.PENDING;

    private String withdrawalId;

    private String depositId;

    private String errorMessage;

    @Column(nullable = false)
    private Currency currency;

    @Column(nullable = false)
    private String description;

    public void updateWithdrawal(String withdrawalId) {
        this.withdrawalId = withdrawalId;
        this.status = RemittanceStatus.WITHDRAWN;
    }

    public void updateDeposit(String depositId) {
        this.depositId = depositId;
        this.status = RemittanceStatus.DEPOSITED;
    }

    public void updateStatus(RemittanceStatus status) {
        if(!this.status.isValidTransition(status)){
            throw new IllegalStateException("Invalid status transition from " + this.status + " to " + status);
        }
        this.status = status;
    }

    public void markAsFailed(String errorMessage) {
        this.status = RemittanceStatus.FAILED;
        this.errorMessage = errorMessage;
    }
}
