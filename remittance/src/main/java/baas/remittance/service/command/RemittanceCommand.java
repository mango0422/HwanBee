package baas.remittance.service.command;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * ① API·gRPC 계층 → ② RemittanceTxService 로 내려보내는
 *  “불변(immutable) 명령 객체”입니다.
 *
 * - transactionId가 없으면 내부에서 UUID를 자동 생성합니다.
 */
public record RemittanceCommand(

        @NotBlank String transactionId,
		@NotBlank String clientTransactionId,

        @NotBlank String fromAccountNumber,
        @NotBlank String toAccountNumber,
        @Positive BigDecimal amount,
        @NotBlank String currency,          // ISO-4217
        String description
) {
}
