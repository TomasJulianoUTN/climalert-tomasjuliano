package com.climalert.scheduler;

import com.climalert.model.WeatherRecord;
import com.climalert.service.AlertEmailService;
import com.climalert.service.WeatherHistoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Cada 1 minuto analiza la ultima medicion disponible y, si las
 * condiciones son criticas, dispara el envio de la alerta por correo
 * (punto 2 del enunciado). El envio de correo es @Async, por lo que
 * este metodo no se bloquea esperando a que el mail salga.
 */
@Component
public class AlertScheduler {

    private static final Logger log = LoggerFactory.getLogger(AlertScheduler.class);

    @Value("${climalert.alert.temp-threshold}")
    private double tempThreshold;

    @Value("${climalert.alert.humidity-threshold}")
    private int humidityThreshold;

    private final WeatherHistoryService weatherHistoryService;
    private final AlertEmailService alertEmailService;

    public AlertScheduler(WeatherHistoryService weatherHistoryService, AlertEmailService alertEmailService) {
        this.weatherHistoryService = weatherHistoryService;
        this.alertEmailService = alertEmailService;
    }

    @Scheduled(cron = "0 * * * * *")
    public void checkAlerts() {
        weatherHistoryService.getLast().ifPresentOrElse(this::evaluate,
                () -> log.debug("Todavia no hay mediciones registradas, se omite el chequeo de alertas"));
    }

    private void evaluate(WeatherRecord record) {
        if (record.isCritical(tempThreshold, humidityThreshold)) {
            log.warn("Condicion climatica critica detectada: {}", record);
            alertEmailService.sendAlertAsync(record);
        } else {
            log.info("Clima dentro de parametros normales: {}", record);
        }
    }
}
