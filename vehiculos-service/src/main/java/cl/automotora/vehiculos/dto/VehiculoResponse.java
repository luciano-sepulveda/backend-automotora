package cl.automotora.vehiculos.dto;

import cl.automotora.vehiculos.entity.EstadoVehiculo;
import java.math.BigDecimal;

public record VehiculoResponse(Long id, String patente, String marca, String modelo,
                               Integer anio, BigDecimal precio, Long kilometraje, EstadoVehiculo estado) {
}
