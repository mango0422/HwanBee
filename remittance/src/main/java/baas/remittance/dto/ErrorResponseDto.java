package baas.remittance.dto;

import java.time.Instant;

public record ErrorResponseDto(
        String timestamp,
        boolean success,
        int status,
        String code,
        String message
) {
    public static ErrorResponseDto of(int status, String code, String message) {
        return new ErrorResponseDto(
                Instant.now().toString(),
                false,
                status,
                code,
                message
        );
    }
}
