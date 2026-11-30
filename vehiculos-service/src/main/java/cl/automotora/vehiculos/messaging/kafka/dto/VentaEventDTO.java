package cl.automotora.vehiculos.messaging.kafka.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VentaEventDTO(
        @NotNull @Positive Long ventaId,
        @NotNull @Positive Long vehiculoId,
        @NotNull @Positive BigDecimal monto,
        @NotBlank String estado,
        @NotNull LocalDateTime fecha) {
}
