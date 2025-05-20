package baas.remittance.entity;

import lombok.Getter;

@Getter
public enum RemittanceStatus {
    PENDING("PENDING"),
    WITHDRAWN("WITHDRAWN"),
    DEPOSITED("DEPOSITED"),
    SUCCESS("SUCCESS"),
    FAILED("FAILED"),
    COMPENSATED("COMPENSATED"),;

    private final String status;

    RemittanceStatus(String status) {
        this.status = status;
    }
}
