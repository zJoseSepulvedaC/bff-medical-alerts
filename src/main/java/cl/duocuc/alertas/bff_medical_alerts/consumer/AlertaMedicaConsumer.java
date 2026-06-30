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
public class AlertaMedicaConsumer {

    private final AlertaMedicaRepository repository;

    @RabbitListener(queues = RabbitMQConfig.DB_QUEUE)
    public void consumeAlerta(AlertaMedica alerta) {
        log.info("==========================================================");
        log.info("[CONSUMIDOR 1 - BASE DE DATOS] Mensaje de alerta recibido:");
        log.info("Rut Paciente   : {}", alerta.getRutPaciente());
        log.info("Nombre Paciente: {}", alerta.getNombrePaciente());
        log.info("Signo Vital    : {}", alerta.getSignoVital());
        log.info("Valor Lectura  : {}", alerta.getValorLectura());
        log.info("Estado Alerta  : {}", alerta.getEstadoAlerta());
        log.info("==========================================================");

        try {
            // Guardar el mensaje en la base de datos Oracle
            AlertaMedica alertaGuardada = repository.save(alerta);
            log.info("Alerta persistida en la Base de Datos Oracle con ID: {}", alertaGuardada.getId());
        } catch (Exception e) {
            log.error("Error al persistir la alerta médica en la base de datos Oracle: ", e);
        }
    }
}
