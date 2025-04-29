package baas.infra.test;

public class CompensationEventDto {

    private String transactionId;
    private String reason;
    private String details;

    public CompensationEventDto() {}

    public CompensationEventDto(String transactionId, String reason, String details) {
        this.transactionId = transactionId;
        this.reason = reason;
        this.details = details;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
