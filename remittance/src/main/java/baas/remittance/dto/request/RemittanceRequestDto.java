package baas.remittance.dto.request;

import lombok.Builder;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

import lombok.Builder;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Builder
public record RemittanceRequestDto(
    @NotBlank(message = "partnerTransactionId는 필수입니다.")
    String partnerTransactionId,

    @NotBlank(message = "fromAccountNumber는 필수입니다.")
    @Pattern(regexp = "\\d+-\\d+-\\d+", message = "올바른 계좌번호 형식이 아닙니다.")
    String fromAccountNumber,


    @NotBlank(message = "toAccountNumber는 필수입니다.")
    @Pattern(regexp = "\\d+-\\d+-\\d+", message = "올바른 계좌번호 형식이 아닙니다.")
    String toAccountNumber,

    @NotNull(message = "amount는 필수입니다.")
    @Positive(message = "amount는 0보다 커야 합니다.")
    BigDecimal amount,

    @NotBlank(message = "currency는 필수입니다.")
    @Pattern(regexp = "KRW|USD|EUR|JPY|CNY|VND|INR", message = "지원하지 않는 통화 코드입니다.")
    String currency,

    String description
) {}
