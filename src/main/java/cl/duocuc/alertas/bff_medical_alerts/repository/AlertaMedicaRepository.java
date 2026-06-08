package cl.duocuc.alertas.bff_medical_alerts.repository;

import cl.duocuc.alertas.bff_medical_alerts.model.AlertaMedica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AlertaMedicaRepository extends JpaRepository<AlertaMedica, Long> {
}
