package cl.duocuc.alertas.bff_medical_alerts.producer;

import cl.duocuc.alertas.bff_medical_alerts.config.RabbitMQConfig;
import cl.duocuc.alertas.bff_medical_alerts.model.AlertaMedica;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Random;

@Component
@RequiredArgsConstructor
@Slf4j
public class ResumenPeriodicoProducer {

    private final RabbitTemplate rabbitTemplate;
    private final Random random = new Random();

    // Tarea programada: Se ejecuta cada 5 minutos (300,000 milisegundos)
    // Para facilidades de demostración en tu video, lo configuramos con una tasa de ejecución rápida de 1 minuto (60000ms)
    @Scheduled(fixedRate = 300000)
    public void enviarResumenPeriodico() {
        log.info("[Productor 2 - Resumen Periódico]: Generando reporte histórico de señales vitales...");

        AlertaMedica resumen = new AlertaMedica();
        resumen.setRutPaciente("99.888.777-6");
        resumen.setNombrePaciente("Paciente Historico");
        
        // Simular lecturas normales periódicas
        resumen.setSignoVital("Temperatura Corporal");
        double tempSimulada = 36.0 + (37.5 - 36.0) * random.nextDouble();
        resumen.setValorLectura(Math.round(tempSimulada * 10.0) / 10.0);
        resumen.setEstadoAlerta("NORMAL");
        resumen.setFechaRegistro(LocalDateTime.now());

        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "", resumen);
            log.info("[Productor 2]: Resumen periódico enviado al Fanout Exchange de RabbitMQ: Temp={}", resumen.getValorLectura());
        } catch (Exception e) {
            log.error("[Productor 2]: Error al enviar el resumen periódico a la cola: ", e);
        }
    }
}
