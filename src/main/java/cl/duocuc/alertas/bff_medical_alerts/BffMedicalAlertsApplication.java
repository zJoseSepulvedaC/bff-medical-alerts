package cl.duocuc.alertas.bff_medical_alerts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BffMedicalAlertsApplication {

	public static void main(String[] args) {
		SpringApplication.run(BffMedicalAlertsApplication.class, args);
	}

}
