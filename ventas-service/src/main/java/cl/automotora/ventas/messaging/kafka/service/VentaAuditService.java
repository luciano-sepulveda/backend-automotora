package cl.automotora.ventas.messaging.kafka.service;

import cl.automotora.ventas.messaging.kafka.dto.VentaEventDTO;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class VentaAuditService {
    private static final Logger log = LoggerFactory.getLogger(VentaAuditService.class);
    private final Validator validator;

    public VentaAuditService(Validator validator) {
        this.validator = validator;
    }

    public void record(VentaEventDTO event) {
        if (event == null) {
            throw new IllegalArgumentException("Payload ventas.eventos inválido: no puede ser null");
        }
        var violations = validator.validate(event);
        if (!violations.isEmpty()) {
            throw new IllegalArgumentException("Payload ventas.eventos inválido: " + violations);
        }
        log.info("Auditoría de venta: ventaId={}, vehiculoId={}, estado={}, monto={}",
                event.ventaId(), event.vehiculoId(), event.estado(), event.monto());
    }
}
