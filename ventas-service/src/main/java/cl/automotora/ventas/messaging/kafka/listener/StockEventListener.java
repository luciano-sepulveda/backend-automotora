package cl.automotora.ventas.messaging.kafka.listener;

import cl.automotora.ventas.messaging.kafka.dto.StockEventDTO;
import cl.automotora.ventas.messaging.kafka.service.VentaAnalyticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class StockEventListener {
    private static final Logger log = LoggerFactory.getLogger(StockEventListener.class);
    private final VentaAnalyticsService service;

    public StockEventListener(VentaAnalyticsService service) {
        this.service = service;
    }

    @KafkaListener(topics = "vehiculos.stock", groupId = "ventas-analytics-group")
    public void onStockEvent(@Payload StockEventDTO event,
                             @Header(KafkaHeaders.RECEIVED_KEY) String key,
                             @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                             @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                             @Header(KafkaHeaders.OFFSET) long offset) {
        log.info("Evento Kafka recibido: topic={}, partition={}, offset={}, key={}",
                topic, partition, offset, key);
        service.processStockUpdate(event);
    }
}
