package baas.exchange.dto;

import java.time.LocalDate;

public record ExchangeRateRequestDto(LocalDate date) {

    public LocalDate dateOrToday() {
        return date != null ? date : LocalDate.now();
    }
}