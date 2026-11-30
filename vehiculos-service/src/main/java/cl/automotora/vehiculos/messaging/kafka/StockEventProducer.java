package cl.automotora.vehiculos.messaging.kafka;

import cl.automotora.vehiculos.messaging.kafka.dto.StockEventDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class StockEventProducer {
    private static final Logger log = LoggerFactory.getLogger(StockEventProducer.class);
    private static final String TOPIC = "vehiculos.stock";
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public StockEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<SendResult<String, Object>> publish(StockEventDTO event) {
        return kafkaTemplate.send(TOPIC, event.vehiculoId().toString(), event)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        log.error("Falló publicación Kafka: topic={}, key={}, estado={}",
                                TOPIC, event.vehiculoId(), event.estado(), error);
                    } else {
                        log.info("Evento Kafka publicado: topic={}, partition={}, offset={}, key={}",
                                result.getRecordMetadata().topic(), result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset(), event.vehiculoId());
                    }
                });
    }
}
