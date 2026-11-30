package cl.automotora.vehiculos.messaging.kafka.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

public record StockEventDTO(
        @NotNull @Positive Long vehiculoId,
        @NotBlank String estado,
        @NotNull Instant timestamp) {
}
