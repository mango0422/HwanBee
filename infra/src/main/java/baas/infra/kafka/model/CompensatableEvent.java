package baas.infra.kafka.model;

import java.time.LocalDateTime;

public record CompensatableEvent<T>(
        String sagaId,
        String stepName,
        T payload,
        LocalDateTime timestamp) {
}
