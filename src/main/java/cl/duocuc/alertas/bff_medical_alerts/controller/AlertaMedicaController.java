package cl.duocuc.alertas.bff_medical_alerts.controller;

import cl.duocuc.alertas.bff_medical_alerts.model.AlertaMedica;
import cl.duocuc.alertas.bff_medical_alerts.repository.AlertaMedicaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alertas")
@CrossOrigin("*")
@RequiredArgsConstructor
public class AlertaMedicaController {

    private final AlertaMedicaRepository repository;
    private final org.springframework.amqp.rabbit.core.RabbitTemplate rabbitTemplate;

    @GetMapping
    public ResponseEntity<List<AlertaMedica>> getAllAlertas() {
        return ResponseEntity.ok(repository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlertaMedica> getAlertaById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createAlerta(@RequestBody AlertaMedica alerta) {
        if (alerta.getRutPaciente() == null || alerta.getRutPaciente().trim().isEmpty() ||
            alerta.getNombrePaciente() == null || alerta.getNombrePaciente().trim().isEmpty() ||
            alerta.getSignoVital() == null || alerta.getSignoVital().trim().isEmpty() ||
            alerta.getValorLectura() == null ||
            alerta.getEstadoAlerta() == null || alerta.getEstadoAlerta().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error de validación: Todos los campos son requeridos.");
        }
        
        // Configurar fecha de registro por si viene nula
        if (alerta.getFechaRegistro() == null) {
            alerta.setFechaRegistro(java.time.LocalDateTime.now());
        }

        // Rol Productor 1: Publicar el mensaje en el Fanout Exchange de forma asíncrona
        try {
            rabbitTemplate.convertAndSend(
                cl.duocuc.alertas.bff_medical_alerts.config.RabbitMQConfig.EXCHANGE_NAME,
                "", // En un Fanout Exchange el Routing Key se deja vacío
                alerta
            );
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                    .body("Alerta recibida e ingresada al Fanout Exchange de RabbitMQ exitosamente.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al publicar la alerta en la cola: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAlerta(@PathVariable Long id, @RequestBody AlertaMedica alertaActualizada) {
        return repository.findById(id)
                .map(alerta -> {
                    if (alertaActualizada.getRutPaciente() == null || alertaActualizada.getRutPaciente().trim().isEmpty() ||
                        alertaActualizada.getNombrePaciente() == null || alertaActualizada.getNombrePaciente().trim().isEmpty() ||
                        alertaActualizada.getSignoVital() == null || alertaActualizada.getSignoVital().trim().isEmpty() ||
                        alertaActualizada.getValorLectura() == null ||
                        alertaActualizada.getEstadoAlerta() == null || alertaActualizada.getEstadoAlerta().trim().isEmpty()) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body("Error de validación: Todos los campos son requeridos para la actualización.");
                    }

                    alerta.setRutPaciente(alertaActualizada.getRutPaciente());
                    alerta.setNombrePaciente(alertaActualizada.getNombrePaciente());
                    alerta.setSignoVital(alertaActualizada.getSignoVital());
                    alerta.setValorLectura(alertaActualizada.getValorLectura());
                    alerta.setEstadoAlerta(alertaActualizada.getEstadoAlerta());
                    if (alertaActualizada.getFechaRegistro() != null) {
                        alerta.setFechaRegistro(alertaActualizada.getFechaRegistro());
                    }
                    
                    return ResponseEntity.ok(repository.save(alerta));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlerta(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
