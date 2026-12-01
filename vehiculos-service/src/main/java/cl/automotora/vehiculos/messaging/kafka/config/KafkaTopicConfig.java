package cl.automotora.vehiculos.messaging.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    @Bean
    NewTopic ventasEventosTopic() {
        return TopicBuilder.name("ventas.eventos").partitions(3).replicas(3)
                .config("cleanup.policy", "delete")
                .config("retention.ms", "604800000").build();
    }

    @Bean
    NewTopic vehiculosStockTopic() {
        return TopicBuilder.name("vehiculos.stock").partitions(3).replicas(3)
                .config("cleanup.policy", "compact").build();
    }

    @Bean
    NewTopic ventasEventosDltTopic() {
        return TopicBuilder.name("ventas.eventos.DLT").partitions(3).replicas(3)
                .config("cleanup.policy", "delete").build();
    }
}
