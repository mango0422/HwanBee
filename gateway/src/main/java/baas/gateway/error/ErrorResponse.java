package baas.gateway.error;
public record ErrorResponse(String timestamp, boolean success, String code, String reason) {}
