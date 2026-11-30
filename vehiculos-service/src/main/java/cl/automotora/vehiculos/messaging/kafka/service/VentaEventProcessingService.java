package cl.automotora.vehiculos.messaging.kafka.service;

import cl.automotora.vehiculos.entity.EstadoVehiculo;
import cl.automotora.vehiculos.messaging.kafka.StockEventProducer;
import cl.automotora.vehiculos.messaging.kafka.dto.StockEventDTO;
import cl.automotora.vehiculos.messaging.kafka.dto.VentaEventDTO;
import cl.automotora.vehiculos.service.VehiculoService;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class VentaEventProcessingService {
    private final Validator validator;
    private final VehiculoService vehiculoService;
    private final StockEventProducer stockEventProducer;

    public VentaEventProcessingService(Validator validator, VehiculoService vehiculoService,
                                       StockEventProducer stockEventProducer) {
        this.validator = validator;
        this.vehiculoService = vehiculoService;
        this.stockEventProducer = stockEventProducer;
    }

    public void process(VentaEventDTO event) {
        if (event == null) {
            throw new IllegalArgumentException("Payload ventas.eventos inválido: no puede ser null");
        }
        var violations = validator.validate(event);
        if (!violations.isEmpty()) {
            throw new IllegalArgumentException("Payload ventas.eventos inválido: " + violations);
        }
        vehiculoService.markAsSold(event.vehiculoId());
        stockEventProducer.publish(new StockEventDTO(event.vehiculoId(), EstadoVehiculo.VENDIDO.name(), Instant.now()));
    }
}
