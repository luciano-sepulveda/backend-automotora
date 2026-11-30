package cl.automotora.vehiculos.dto;

import cl.automotora.vehiculos.entity.EstadoVehiculo;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record VehiculoRequest(
        @NotBlank @Size(max = 12) String patente,
        @NotBlank @Size(max = 80) String marca,
        @NotBlank @Size(max = 100) String modelo,
        @NotNull @Min(1886) @Max(2100) Integer anio,
        @NotNull @DecimalMin("0.0") @Digits(integer = 13, fraction = 2) BigDecimal precio,
        @NotNull @PositiveOrZero Long kilometraje,
        @NotNull EstadoVehiculo estado
) {
}
