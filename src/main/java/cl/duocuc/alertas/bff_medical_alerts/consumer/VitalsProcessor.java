package cl.duocuc.alertas.bff_medical_alerts.consumer;

import cl.duocuc.alertas.bff_medical_alerts.config.KafkaConfig;
import cl.duocuc.alertas.bff_medical_alerts.config.RabbitMQConfig;
import cl.duocuc.alertas.bff_medical_alerts.model.AlertaMedica;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class VitalsProcessor {

    private final RabbitTemplate rabbitTemplate;

    // Consume mensajes de señales vitales de Kafka (Streaming)
    @KafkaListener(topics = KafkaConfig.TOPIC_SENALES, groupId = "medical-vitals-processor-group")
    public void processVitals(AlertaMedica vitals) {
        log.info("[CONSUMIDOR 1 - Kafka]: Recibida lectura de {} - Signo: {} = {}. Estado: {}", 
                vitals.getNombrePaciente(), vitals.getSignoVital(), vitals.getValorLectura(), vitals.getEstadoAlerta());

        // Lógica de detección de anomalías
        if ("CRITICO".equalsIgnoreCase(vitals.getEstadoAlerta())) {
            log.warn("⚠️ ¡ANOMALÍA DETECTADA! Paciente: {} con {} en {} (Fuera de rango). Redirigiendo a Cola RabbitMQ...", 
                    vitals.getNombrePaciente(), vitals.getSignoVital(), vitals.getValorLectura());
            
            try {
                // Actúa como Productor hacia la cola de RabbitMQ (Función 1 de Colas)
                rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_ALERTAS, RabbitMQConfig.ROUTING_KEY_ALERTAS, vitals);
                log.info("[PRODUCTOR 2 - RabbitMQ]: Evento de anomalía publicado con éxito en RabbitMQ 'alertas_queue'.");
            } catch (Exception e) {
                log.error("[Procesador]: Error al redirigir la anomalía a RabbitMQ: ", e);
            }
        }
    }
}
