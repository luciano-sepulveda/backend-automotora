package cl.automotora.ventas.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class RabbitMessagingConfiguration {
    public static final String VENTAS_EXCHANGE = "ventas.exchange";
    public static final String VENTAS_QUEUE = "ventas";
    public static final String VENTAS_ROUTING_KEY = "ventas";
    public static final String VENTAS_DLX = "ventas.dlx";
    public static final String VENTAS_DLQ = "ventas.dlq";
    public static final String VENTAS_DLQ_ROUTING_KEY = "ventas.dlq";

    @Bean
    DirectExchange ventasExchange() {
        return new DirectExchange(VENTAS_EXCHANGE, true, false);
    }

    @Bean
    Queue ventasQueue() {
        return new Queue(VENTAS_QUEUE, true, false, false, Map.of(
                "x-dead-letter-exchange", VENTAS_DLX,
                "x-dead-letter-routing-key", VENTAS_DLQ_ROUTING_KEY));
    }

    @Bean
    Binding ventasBinding(Queue ventasQueue, DirectExchange ventasExchange) {
        return BindingBuilder.bind(ventasQueue).to(ventasExchange).with(VENTAS_ROUTING_KEY);
    }

    @Bean
    DirectExchange ventasDeadLetterExchange() {
        return new DirectExchange(VENTAS_DLX, true, false);
    }

    @Bean
    Queue ventasDeadLetterQueue() {
        return new Queue(VENTAS_DLQ, true);
    }

    @Bean
    Binding ventasDeadLetterBinding(Queue ventasDeadLetterQueue, DirectExchange ventasDeadLetterExchange) {
        return BindingBuilder.bind(ventasDeadLetterQueue).to(ventasDeadLetterExchange)
                .with(VENTAS_DLQ_ROUTING_KEY);
    }

    @Bean
    Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                  Jackson2JsonMessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }

    @Bean
    RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }
}
