package cl.automotora.ventas.messaging.kafka;

import cl.automotora.ventas.messaging.kafka.dto.VentaEventDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class VentaEventProducer {
    private static final Logger log = LoggerFactory.getLogger(VentaEventProducer.class);
    private static final String TOPIC = "ventas.eventos";
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public VentaEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<SendResult<String, Object>> publish(VentaEventDTO event) {
        return kafkaTemplate.send(TOPIC, event.vehiculoId().toString(), event)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        log.error("Falló publicación Kafka: topic={}, key={}, ventaId={}",
                                TOPIC, event.vehiculoId(), event.ventaId(), error);
                    } else {
                        log.info("Evento Kafka publicado: topic={}, partition={}, offset={}, key={}",
                                result.getRecordMetadata().topic(), result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset(), event.vehiculoId());
                    }
                });
    }
}
