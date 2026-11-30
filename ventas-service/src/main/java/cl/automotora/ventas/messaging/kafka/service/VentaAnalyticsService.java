package cl.automotora.ventas.messaging.kafka.service;

import cl.automotora.ventas.messaging.kafka.dto.StockEventDTO;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class VentaAnalyticsService {
    private static final Logger log = LoggerFactory.getLogger(VentaAnalyticsService.class);
    private final Validator validator;

    public VentaAnalyticsService(Validator validator) {
        this.validator = validator;
    }

    public void processStockUpdate(StockEventDTO event) {
        if (event == null) {
            throw new IllegalArgumentException("Payload vehiculos.stock inválido: no puede ser null");
        }
        validate(event);
        log.info("Actualización de stock recibida para analítica: vehiculoId={}, estado={}, timestamp={}",
                event.vehiculoId(), event.estado(), event.timestamp());
    }

    private void validate(StockEventDTO event) {
        var violations = validator.validate(event);
        if (!violations.isEmpty()) {
            throw new IllegalArgumentException("Payload vehiculos.stock inválido: " + violations);
        }
    }
}
