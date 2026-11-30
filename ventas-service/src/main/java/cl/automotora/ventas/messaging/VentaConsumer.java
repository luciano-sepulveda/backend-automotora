package cl.automotora.ventas.messaging;

import cl.automotora.ventas.config.RabbitMessagingConfiguration;
import cl.automotora.ventas.dto.VentaEventDTO;
import cl.automotora.ventas.service.VentaSqsPublisher;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;

@Component
public class VentaConsumer {
    private static final Logger log = LoggerFactory.getLogger(VentaConsumer.class);

    private final VentaSqsPublisher sqsPublisher;

    public VentaConsumer(VentaSqsPublisher sqsPublisher) {
        this.sqsPublisher = sqsPublisher;
    }

    @RabbitListener(queues = RabbitMessagingConfiguration.VENTAS_QUEUE, ackMode = "MANUAL")
    public void consume(VentaEventDTO event, Channel channel,
                       @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        String invalidReason = invalidReason(event);
        if (invalidReason != null) {
            channel.basicNack(deliveryTag, false, false);
            log.warn("NACK venta={} motivo={} enviado a DLQ",
                    event == null ? null : event.id(), invalidReason);
            return;
        }

        sqsPublisher.publish(event);
        channel.basicAck(deliveryTag, false);
        log.info("ACK venta={} procesada y enviada a SQS", event.id());
    }

    @RabbitListener(queues = RabbitMessagingConfiguration.VENTAS_DLQ)
    public void consumeDeadLetter(Message message) {
        Object reason = message.getMessageProperties().getHeaders().get("x-first-death-reason");
        if (reason == null) {
            reason = message.getMessageProperties().getHeaders().get("x-death");
        }
        String payload = new String(message.getBody(), java.nio.charset.StandardCharsets.UTF_8);
        log.error("Mensaje muerto recibido: payload={}, causa={}", payload,
                reason == null ? "causa no informada por RabbitMQ" : reason);
    }

    private String invalidReason(VentaEventDTO event) {
        if (event == null) {
            return "evento ausente";
        }
        if (event.vehiculoId() == null) {
            return "vehiculoId es nulo";
        }
        if (event.monto() == null || event.monto().compareTo(BigDecimal.ZERO) <= 0) {
            return "monto debe ser mayor que cero";
        }
        return null;
    }
}
