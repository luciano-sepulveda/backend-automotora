package cl.automotora.ventas.dto;

import cl.automotora.ventas.entity.EstadoVenta;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VentaEventDTO(Long id, Long vehiculoId, String clienteRut, String clienteNombre,
                            BigDecimal monto, EstadoVenta estado, LocalDateTime fecha) {
    public static VentaEventDTO from(VentaResponse venta) {
        return new VentaEventDTO(venta.id(), venta.vehiculoId(), venta.clienteRut(),
                venta.clienteNombre(), venta.monto(), venta.estado(), venta.fecha());
    }
}
