package cl.duocuc.alertas.bff_medical_alerts.consumer;

import cl.duocuc.alertas.bff_medical_alerts.config.KafkaConfig;
import cl.duocuc.alertas.bff_medical_alerts.model.AlertaMedica;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class VitalsProcessor {

    private final KafkaTemplate<String, AlertaMedica> kafkaTemplate;

    // Consume mensajes de señales vitales de Kafka
    @KafkaListener(topics = KafkaConfig.TOPIC_SENALES, groupId = "medical-vitals-processor-group")
    public void processVitals(AlertaMedica vitals) {
        log.info("[CONSUMIDOR 1 - Procesamiento]: Recibida lectura de {} - Signo: {} = {}. Estado: {}", 
                vitals.getNombrePaciente(), vitals.getSignoVital(), vitals.getValorLectura(), vitals.getEstadoAlerta());

        // Lógica de detección de anomalías
        if ("CRITICO".equalsIgnoreCase(vitals.getEstadoAlerta())) {
            log.warn("⚠️ ¡ANOMALÍA DETECTADA! Paciente: {} con {} en {} (Fuera de rango). Redirigiendo al tópico 'alertas'...", 
                    vitals.getNombrePaciente(), vitals.getSignoVital(), vitals.getValorLectura());
            
            try {
                // Actúa como Productor hacia el tópico de alertas
                kafkaTemplate.send(KafkaConfig.TOPIC_ALERTAS, vitals.getRutPaciente(), vitals);
                log.info("[PRODUCTOR 2 - Procesamiento]: Evento de anomalía publicado con éxito en el tópico 'alertas'.");
            } catch (Exception e) {
                log.error("[Procesador]: Error al redirigir la anomalía a Kafka: ", e);
            }
        }
    }
}
