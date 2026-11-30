package cl.automotora.vehiculos.messaging.kafka.listener;

import cl.automotora.vehiculos.messaging.kafka.dto.VentaEventDTO;
import cl.automotora.vehiculos.messaging.kafka.service.VentaEventProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class VentaEventListener {
    private static final Logger log = LoggerFactory.getLogger(VentaEventListener.class);
    private final VentaEventProcessingService service;

    public VentaEventListener(VentaEventProcessingService service) {
        this.service = service;
    }

    @KafkaListener(topics = "ventas.eventos", groupId = "vehiculos-stock-group", concurrency = "3")
    public void onVentaEvent(@Payload VentaEventDTO event,
                             @Header(KafkaHeaders.RECEIVED_KEY) String key,
                             @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                             @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                             @Header(KafkaHeaders.OFFSET) long offset) {
        log.info("Evento Kafka recibido: topic={}, partition={}, offset={}, key={}",
                topic, partition, offset, key);
        service.process(event);
    }
}
