package cl.duocuc.alertas.bff_medical_alerts.producer;

import cl.duocuc.alertas.bff_medical_alerts.config.KafkaConfig;
import cl.duocuc.alertas.bff_medical_alerts.model.AlertaMedica;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Random;

@Component
@RequiredArgsConstructor
@Slf4j
public class VitalsProducer {

    private final KafkaTemplate<String, AlertaMedica> kafkaTemplate;
    private final Random random = new Random();

    // Simula y publica señales vitales continuamente cada 1 segundo (1000 milisegundos)
    @Scheduled(fixedRate = 1000)
    public void generateAndSendVitals() {
        // Simular lecturas normales o críticas aleatorias para representar datos de dispositivos médicos reales
        AlertaMedica vitals = new AlertaMedica();
        
        // Asignación de datos ficticios del paciente
        int randVal = random.nextInt(3);
        if (randVal == 0) {
            vitals.setRutPaciente("20.123.456-7");
            vitals.setNombrePaciente("Diego Diaz");
        } else if (randVal == 1) {
            vitals.setRutPaciente("18.987.654-3");
            vitals.setNombrePaciente("Sofia Gomez");
        } else {
            vitals.setRutPaciente("15.111.222-K");
            vitals.setNombrePaciente("Carlos Soto");
        }

        // Selección de signo vital aleatorio
        int signVal = random.nextInt(3);
        if (signVal == 0) {
            vitals.setSignoVital("Frecuencia Cardíaca");
            // Frecuencia cardíaca normal (60-100), pero ocasionalmente simula arritmia / estado crítico
            double pulse = 50 + random.nextInt(85); // Rango: 50 a 135
            vitals.setValorLectura(pulse);
            vitals.setEstadoAlerta(pulse < 60 || pulse > 100 ? "CRITICO" : "NORMAL");
        } else if (signVal == 1) {
            vitals.setSignoVital("Presión Arterial");
            // Sistólica promedio
            double bp = 100 + random.nextInt(90); // Rango: 100 a 190
            vitals.setValorLectura(bp);
            vitals.setEstadoAlerta(bp < 110 || bp > 140 ? "CRITICO" : "NORMAL");
        } else {
            vitals.setSignoVital("Saturación de Oxígeno");
            // O2 normal (95-100), crítico menor a 94
            double o2 = 88 + random.nextInt(13); // Rango: 88 a 100
            vitals.setValorLectura(o2);
            vitals.setEstadoAlerta(o2 < 94 ? "CRITICO" : "NORMAL");
        }

        vitals.setFechaRegistro(LocalDateTime.now());

        try {
            // Publicar el flujo en el tópico "senales_vitales"
            kafkaTemplate.send(KafkaConfig.TOPIC_SENALES, vitals.getRutPaciente(), vitals);
            log.info("[PRODUCTOR 1 - Señales Vitales]: Enviada lectura de {} a senales_vitales: Valor={}, Estado={}",
                    vitals.getNombrePaciente(), vitals.getValorLectura(), vitals.getEstadoAlerta());
        } catch (Exception e) {
            log.error("[PRODUCTOR 1]: Error al publicar en el tópico senales_vitales: ", e);
        }
    }
}
