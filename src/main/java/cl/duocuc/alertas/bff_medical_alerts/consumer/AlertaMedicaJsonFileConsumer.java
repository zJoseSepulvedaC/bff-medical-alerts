package cl.duocuc.alertas.bff_medical_alerts.consumer;

import cl.duocuc.alertas.bff_medical_alerts.config.RabbitMQConfig;
import cl.duocuc.alertas.bff_medical_alerts.model.AlertaMedica;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

@Service
@Slf4j
public class AlertaMedicaJsonFileConsumer {

    private final ObjectMapper objectMapper;
    // Directorio donde se guardarán los archivos JSON en el sistema de archivos del hospital
    private static final String OUTPUT_DIR_PATH = "./alerts-json/";

    public AlertaMedicaJsonFileConsumer() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        
        // Crear el directorio de salida si no existe localmente
        File directory = new File(OUTPUT_DIR_PATH);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    @RabbitListener(queues = RabbitMQConfig.JSON_QUEUE)
    public void consumeAndWriteJson(AlertaMedica alerta) {
        log.info("==========================================================");
        log.info("[CONSUMIDOR 2 - ARCHIVOS JSON] Mensaje de alerta recibido:");
        log.info("Rut Paciente   : {}", alerta.getRutPaciente());
        log.info("Nombre Paciente: {}", alerta.getNombrePaciente());
        log.info("Signo Vital    : {}", alerta.getSignoVital());
        log.info("==========================================================");

        // Definir nombre de archivo unico por paciente y marca de tiempo
        String fileName = OUTPUT_DIR_PATH + "alerta_" + alerta.getRutPaciente().replace(".", "").replace("-", "") + "_" + System.currentTimeMillis() + ".json";
        
        try {
            File jsonFile = new File(fileName);
            // Serializar el objeto Java a archivo fisico JSON
            objectMapper.writeValue(jsonFile, alerta);
            log.info("[Consumidor 2]: Archivo de auditoría generado correctamente en la ruta: {}", jsonFile.getAbsolutePath());
        } catch (IOException e) {
            log.error("[Consumidor 2]: Error al serializar la alerta en archivo JSON: ", e);
        }
    }
}
