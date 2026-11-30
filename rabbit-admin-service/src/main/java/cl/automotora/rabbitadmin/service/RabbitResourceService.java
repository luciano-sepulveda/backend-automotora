package cl.automotora.rabbitadmin.service;

import cl.automotora.rabbitadmin.dto.BindingRequest;
import cl.automotora.rabbitadmin.dto.ExchangeRequest;
import cl.automotora.rabbitadmin.dto.QueueRequest;
import cl.automotora.rabbitadmin.dto.QueueSummary;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Exchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.Binding.DestinationType;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Locale;

@Service
public class RabbitResourceService {
    private static final Logger log = LoggerFactory.getLogger(RabbitResourceService.class);

    private final RabbitAdmin rabbitAdmin;
    private final RestClient managementClient;

    public RabbitResourceService(RabbitAdmin rabbitAdmin,
                                 @Value("${rabbit.management.url}") String managementUrl,
                                 @Value("${rabbit.management.username}") String username,
                                 @Value("${rabbit.management.password}") String password) {
        this.rabbitAdmin = rabbitAdmin;
        this.managementClient = RestClient.builder()
                .baseUrl(managementUrl)
                .defaultHeaders(headers -> headers.setBasicAuth(username, password))
                .build();
    }

    public List<QueueSummary> listQueues() {
        List<QueueSummary> queues = managementClient.get().uri("/api/queues")
                .retrieve().body(new ParameterizedTypeReference<>() {});
        if (queues == null) {
            throw new IllegalStateException("RabbitMQ Management devolvió una lista de colas vacía");
        }
        return queues;
    }

    public void createQueue(QueueRequest request) {
        rabbitAdmin.declareQueue(new Queue(request.name(), Boolean.TRUE.equals(request.durable())));
        log.info("Cola RabbitMQ creada: {}", request.name());
    }

    public void deleteQueue(String name) {
        rabbitAdmin.deleteQueue(name);
        log.info("Cola RabbitMQ eliminada: {}", name);
    }

    public void createExchange(ExchangeRequest request) {
        String type = request.type().toLowerCase(Locale.ROOT);
        Exchange exchange = switch (type) {
            case "direct" -> ExchangeBuilder.directExchange(request.name()).durable(Boolean.TRUE.equals(request.durable())).build();
            case "fanout" -> ExchangeBuilder.fanoutExchange(request.name()).durable(Boolean.TRUE.equals(request.durable())).build();
            case "topic" -> ExchangeBuilder.topicExchange(request.name()).durable(Boolean.TRUE.equals(request.durable())).build();
            case "headers" -> ExchangeBuilder.headersExchange(request.name()).durable(Boolean.TRUE.equals(request.durable())).build();
            default -> throw new IllegalArgumentException("Tipo de exchange no soportado: " + request.type());
        };
        rabbitAdmin.declareExchange(exchange);
        log.info("Exchange RabbitMQ creado: nombre={}, tipo={}", request.name(), type);
    }

    public void deleteExchange(String name) {
        rabbitAdmin.deleteExchange(name);
        log.info("Exchange RabbitMQ eliminado: {}", name);
    }

    public void createBinding(BindingRequest request) {
        rabbitAdmin.declareBinding(new Binding(request.queue(), DestinationType.QUEUE,
                request.exchange(), request.routingKey(), null));
        log.info("Binding RabbitMQ creado: exchange={}, cola={}, routingKey={}",
                request.exchange(), request.queue(), request.routingKey());
    }

    public void deleteBinding(BindingRequest request) {
        rabbitAdmin.removeBinding(new Binding(request.queue(), DestinationType.QUEUE,
                request.exchange(), request.routingKey(), null));
        log.info("Binding RabbitMQ eliminado: exchange={}, cola={}, routingKey={}",
                request.exchange(), request.queue(), request.routingKey());
    }
}
