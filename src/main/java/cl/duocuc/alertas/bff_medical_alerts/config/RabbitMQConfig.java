package cl.duocuc.alertas.bff_medical_alerts.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "alertas.fanout.exchange";
    public static final String DB_QUEUE = "alertas.db.queue";
    public static final String JSON_QUEUE = "alertas.json.queue";

    @Bean
    public FanoutExchange fanoutExchange() {
        return new FanoutExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue dbQueue() {
        return new Queue(DB_QUEUE, true);
    }

    @Bean
    public Queue jsonQueue() {
        return new Queue(JSON_QUEUE, true);
    }

    @Bean
    public Binding bindingDb(Queue dbQueue, FanoutExchange fanoutExchange) {
        return BindingBuilder.bind(dbQueue).to(fanoutExchange);
    }

    @Bean
    public Binding bindingJson(Queue jsonQueue, FanoutExchange fanoutExchange) {
        return BindingBuilder.bind(jsonQueue).to(fanoutExchange);
    }

    @Bean
    public Jackson2JsonMessageConverter producerJackson2MessageConverter() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
