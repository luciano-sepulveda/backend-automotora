package cl.automotora.ventas.messaging.kafka.listener;

import cl.automotora.ventas.messaging.kafka.dto.VentaEventDTO;
import cl.automotora.ventas.messaging.kafka.service.VentaAuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class VentaAuditListener {
    private static final Logger log = LoggerFactory.getLogger(VentaAuditListener.class);
    private final VentaAuditService service;

    public VentaAuditListener(VentaAuditService service) {
        this.service = service;
    }

    @KafkaListener(topics = "ventas.eventos", groupId = "auditoria-group")
    public void onVentaEvent(@Payload VentaEventDTO event,
                             @Header(KafkaHeaders.RECEIVED_KEY) String key,
                             @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                             @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                             @Header(KafkaHeaders.OFFSET) long offset) {
        log.info("Evento Kafka recibido: topic={}, partition={}, offset={}, key={}",
                topic, partition, offset, key);
        service.record(event);
    }
}
