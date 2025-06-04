package baas.remittance.service.command;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * ① API·gRPC 계층 → ② RemittanceTxService 로 내려보내는
 *  “불변(immutable) 명령 객체”입니다.
 *
 * - transactionId가 없으면 내부에서 UUID를 자동 생성합니다.
 */
public record RemittanceCommand(

        @NotBlank String transactionId,
        @NotBlank String fromAccountNumber,
        @NotBlank String toAccountNumber,
        @Positive BigDecimal amount,
        @NotBlank String currency,          // ISO-4217
        String description
) {

    /** Builder 패턴 대체용 Factory */
    public static RemittanceCommand of(
            String fromAccountNumber,
            String toAccountNumber,
            BigDecimal amount,
            String currency,
            String description) {

        return new RemittanceCommand(
                UUID.randomUUID().toString(),   // idempotency key
                fromAccountNumber,
                toAccountNumber,
                amount,
                currency,
                description
        );
    }
}
