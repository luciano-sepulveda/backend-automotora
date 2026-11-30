package cl.automotora.ventas.dto;

import cl.automotora.ventas.entity.EstadoVenta;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VentaResponse(Long id, Long vehiculoId, String clienteRut, String clienteNombre,
                            BigDecimal monto, EstadoVenta estado, LocalDateTime fecha) {
}
