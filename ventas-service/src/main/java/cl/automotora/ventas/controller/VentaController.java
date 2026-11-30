package cl.automotora.ventas.controller;

import cl.automotora.ventas.dto.VentaRequest;
import cl.automotora.ventas.dto.VentaResponse;
import cl.automotora.ventas.dto.VentaEventDTO;
import cl.automotora.ventas.config.RabbitMessagingConfiguration;
import cl.automotora.ventas.messaging.kafka.VentaEventProducer;
import cl.automotora.ventas.service.VentaService;
import jakarta.validation.Valid;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {
    private static final Logger log = LoggerFactory.getLogger(VentaController.class);

    private final VentaService service;
    private final RabbitTemplate rabbitTemplate;
    private final VentaEventProducer kafkaProducer;

    public VentaController(VentaService service, RabbitTemplate rabbitTemplate, VentaEventProducer kafkaProducer) {
        this.service = service;
        this.rabbitTemplate = rabbitTemplate;
        this.kafkaProducer = kafkaProducer;
    }

    @GetMapping
    public List<VentaResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public VentaResponse findById(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    public ResponseEntity<VentaResponse> create(@Valid @RequestBody VentaRequest request) {
        VentaResponse created = service.create(request);
        rabbitTemplate.convertAndSend(RabbitMessagingConfiguration.VENTAS_EXCHANGE,
                RabbitMessagingConfiguration.VENTAS_ROUTING_KEY, VentaEventDTO.from(created));
        log.info("Evento de venta publicado: ventaId={}, exchange={}, routingKey={}",
                created.id(), RabbitMessagingConfiguration.VENTAS_EXCHANGE,
                RabbitMessagingConfiguration.VENTAS_ROUTING_KEY);
        kafkaProducer.publish(new cl.automotora.ventas.messaging.kafka.dto.VentaEventDTO(
                created.id(), created.vehiculoId(), created.monto(), created.estado().name(), created.fecha()));
        return ResponseEntity.created(URI.create("/api/ventas/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public VentaResponse update(@PathVariable Long id, @Valid @RequestBody VentaRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
