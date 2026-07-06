package com.climalert.service;

import com.climalert.model.WeatherRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertEmailService {

    private static final Logger log = LoggerFactory.getLogger(AlertEmailService.class);

    private static final List<String> RECIPIENTS = List.of(
            "admin@clima.com",
            "emergencias@clima.com",
            "meteorologia@clima.com"
    );

    private final JavaMailSender mailSender;

    public AlertEmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async("emailTaskExecutor")
    public void sendAlertAsync(WeatherRecord record) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(RECIPIENTS.toArray(new String[0]));
        message.setSubject("[Climalert] Alerta meteorologica - " + record.location());
        message.setText(buildBody(record));
        try {
            mailSender.send(message);
            log.info("Correo de alerta enviado correctamente para {}", record.location());
        } catch (Exception e) {
            log.error("Error enviando el correo de alerta", e);
        }
    }

    private String buildBody(WeatherRecord record) {
        return """
                Se ha detectado una condicion climatica peligrosa.

                Ubicacion: %s
                Temperatura: %.1f C
                Humedad: %d%%
                Condicion: %s
                Ultima actualizacion (proveedor): %s
                Medicion registrada: %s
                """.formatted(
                record.location(),
                record.tempC(),
                record.humidity(),
                record.condition(),
                record.lastUpdated(),
                record.retrievedAt()
        );
    }
}
