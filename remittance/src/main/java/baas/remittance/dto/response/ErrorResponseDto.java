package baas.remittance.dto.response;

import baas.common.ErrorReason;
import java.time.Instant;

public record ErrorResponseDto(
        String timestamp,
        boolean success,
        int status,
        String code,
        String message // ← ErrorReason.reason과 일치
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

    public static ErrorResponseDto of(ErrorReason reason) {
        return new ErrorResponseDto(
                Instant.now().toString(),
                false,
                reason.getStatus(),
                reason.getCode(),
                reason.getReason()
        );
    }
}
