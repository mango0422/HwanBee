package baas.common.error;

import baas.common.ErrorReason;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Getter
public class ErrorResponse {
    private final String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
    private final boolean success = false;
    private int status;
    private String code;
    private String reason;

    @Builder
    private ErrorResponse(int status, String code, String reason) {
        this.status = status;
        this.code = code;
        this.reason = reason;
    }

    public static ErrorResponse from(ErrorReason errorReason) {
        return ErrorResponse.builder()
                .status (errorReason.getStatus())
                .code(errorReason.getCode())
                .reason(errorReason.getReason())
                .build();
    }
}
