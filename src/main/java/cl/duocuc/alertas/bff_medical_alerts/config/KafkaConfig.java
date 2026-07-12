package cl.duocuc.alertas.bff_medical_alerts.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String TOPIC_SENALES = "senales_vitales";
    public static final String TOPIC_ALERTAS = "alertas";

    @Bean
    public NewTopic senalesTopic() {
        return TopicBuilder.name(TOPIC_SENALES)
                .partitions(3)
                .replicas(3) // Resiliencia de 3 réplicas dado nuestro clúster de 3 brokers
                .build();
    }

    @Bean
    public NewTopic alertasTopic() {
        return TopicBuilder.name(TOPIC_ALERTAS)
                .partitions(3)
                .replicas(3)
                .build();
    }
}
