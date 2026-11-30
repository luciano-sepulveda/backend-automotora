package cl.automotora.ventas.dto;

import cl.automotora.ventas.entity.EstadoVenta;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VentaRequest(
        @NotNull @Positive Long vehiculoId,
        @NotBlank @Size(max = 12) String clienteRut,
        @NotBlank @Size(max = 120) String clienteNombre,
        @NotNull @DecimalMin("0.0") @Digits(integer = 13, fraction = 2) BigDecimal monto,
        @NotNull EstadoVenta estado,
        @NotNull LocalDateTime fecha
) {
}
