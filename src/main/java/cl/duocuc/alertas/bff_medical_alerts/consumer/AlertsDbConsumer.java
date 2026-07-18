package cl.duocuc.alertas.bff_medical_alerts.consumer;

import cl.duocuc.alertas.bff_medical_alerts.config.RabbitMQConfig;
import cl.duocuc.alertas.bff_medical_alerts.model.AlertaMedica;
import cl.duocuc.alertas.bff_medical_alerts.repository.AlertaMedicaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertsDbConsumer {

    private final AlertaMedicaRepository repository;

    // Consume notificaciones de la cola "alertas_queue" de RabbitMQ (Función 2 de Colas)
    @RabbitListener(queues = RabbitMQConfig.QUEUE_ALERTAS)
    public void consumeAndSaveAlert(AlertaMedica alerta) {
        log.info("==========================================================");
        log.info("[CONSUMIDOR 2 - RABBITMQ A BD]: Recibida anomalía desde RabbitMQ.");
        log.info("Paciente : {} ({})", alerta.getNombrePaciente(), alerta.getRutPaciente());
        log.info("Anomalía : {} con valor {}", alerta.getSignoVital(), alerta.getValorLectura());
        log.info("==========================================================");

        try {
            // Guardar en la base de datos Oracle
            AlertaMedica alertaGuardada = repository.save(alerta);
            log.info("[Consumidor 2]: Registro guardado exitosamente en Oracle DB con ID: {}", alertaGuardada.getId());
        } catch (Exception e) {
            log.error("[Consumidor 2]: Error al persistir el registro de alerta en Oracle DB: ", e);
        }
    }
}
