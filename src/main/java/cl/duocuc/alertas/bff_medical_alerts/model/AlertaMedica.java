package cl.duocuc.alertas.bff_medical_alerts.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "ALERTAS_MEDICAS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertaMedica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "RUT_PACIENTE", nullable = false)
    private String rutPaciente;

    @Column(name = "NOMBRE_PACIENTE", nullable = false)
    private String nombrePaciente;

    @Column(name = "SIGNO_VITAL", nullable = false)
    private String signoVital;

    @Column(name = "VALOR_LECTURA", nullable = false)
    private Double valorLectura;

    @Column(name = "ESTADO_ALERTA", nullable = false)
    private String estadoAlerta;

    @Column(name = "FECHA_REGISTRO", nullable = false)
    private LocalDateTime fechaRegistro;

    @PrePersist
    protected void onCreate() {
        if (this.fechaRegistro == null) {
            this.fechaRegistro = LocalDateTime.now();
        }
    }
}
