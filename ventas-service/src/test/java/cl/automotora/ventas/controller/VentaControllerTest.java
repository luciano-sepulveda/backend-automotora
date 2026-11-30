package cl.automotora.ventas.controller;

import cl.automotora.ventas.config.RabbitMessagingConfiguration;
import cl.automotora.ventas.dto.VentaEventDTO;
import cl.automotora.ventas.dto.VentaRequest;
import cl.automotora.ventas.dto.VentaResponse;
import cl.automotora.ventas.entity.EstadoVenta;
import cl.automotora.ventas.service.VentaService;
import cl.automotora.ventas.messaging.kafka.VentaEventProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaControllerTest {
    @Mock VentaService service;
    @Mock RabbitTemplate rabbitTemplate;
    @Mock VentaEventProducer kafkaProducer;

    @Test
    void persistsSaleBeforePublishingItsJsonEvent() {
        VentaController controller = new VentaController(service, rabbitTemplate, kafkaProducer);
        LocalDateTime date = LocalDateTime.parse("2026-11-30T12:00:00");
        VentaRequest request = new VentaRequest(501L, "12345678-5", "Test",
                new BigDecimal("12500000"), EstadoVenta.PENDIENTE, date);
        VentaResponse saved = new VentaResponse(1001L, 501L, "12345678-5", "Test",
                new BigDecimal("12500000"), EstadoVenta.PENDIENTE, date);
        when(service.create(request)).thenReturn(saved);

        var response = controller.create(request);

        assertEquals(201, response.getStatusCode().value());
        InOrder order = inOrder(service, rabbitTemplate, kafkaProducer);
        order.verify(service).create(request);
        order.verify(rabbitTemplate).convertAndSend(RabbitMessagingConfiguration.VENTAS_EXCHANGE,
                RabbitMessagingConfiguration.VENTAS_ROUTING_KEY, VentaEventDTO.from(saved));
        order.verify(kafkaProducer).publish(new cl.automotora.ventas.messaging.kafka.dto.VentaEventDTO(
                saved.id(), saved.vehiculoId(), saved.monto(), saved.estado().name(), saved.fecha()));
        verifyNoMoreInteractions(rabbitTemplate);
    }
}
