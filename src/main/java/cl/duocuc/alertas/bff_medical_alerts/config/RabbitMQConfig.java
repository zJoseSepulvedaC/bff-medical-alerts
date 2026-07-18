package cl.duocuc.alertas.bff_medical_alerts.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String QUEUE_ALERTAS = "alertas_queue";
    public static final String EXCHANGE_ALERTAS = "alertas_exchange";
    public static final String ROUTING_KEY_ALERTAS = "alertas_routing_key";

    @Bean
    public Queue alertasQueue() {
        return new Queue(QUEUE_ALERTAS, true); // durable = true
    }

    @Bean
    public DirectExchange alertasExchange() {
        return new DirectExchange(EXCHANGE_ALERTAS);
    }

    @Bean
    public Binding alertasBinding(Queue alertasQueue, DirectExchange alertasExchange) {
        return BindingBuilder.bind(alertasQueue).to(alertasExchange).with(ROUTING_KEY_ALERTAS);
    }

    @Bean
    public Jackson2JsonMessageConverter producerJackson2MessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(final ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(producerJackson2MessageConverter());
        return rabbitTemplate;
    }
}
