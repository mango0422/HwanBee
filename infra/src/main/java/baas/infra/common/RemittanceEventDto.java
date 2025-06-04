package baas.infra.common;

public record RemittanceEventDto(
        String sagaId,
        String status
) implements HasSagaId { }