package baas.common;

import lombok.Builder;
import lombok.Getter;

@Getter
public class ErrorReason {
    private final String code;
    private final String reason;

    @Builder
    private ErrorReason(String code, String reason) {
        this.code = code;
        this.reason = reason;
    }

    public static ErrorReason of(String code, String reason) {
        return ErrorReason.builder().code(code).reason(reason).build();
    }
}
