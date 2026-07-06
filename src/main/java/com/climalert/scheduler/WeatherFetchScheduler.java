package com.climalert.scheduler;

import com.climalert.client.WeatherApiClient;
import com.climalert.dto.WeatherApiResponse;
import com.climalert.model.WeatherRecord;
import com.climalert.service.WeatherHistoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Cada 5 minutos consulta el clima actual en WeatherAPI y lo guarda
 * en el historial local (punto 1 del enunciado).
 */
@Component
public class WeatherFetchScheduler {

    private static final Logger log = LoggerFactory.getLogger(WeatherFetchScheduler.class);

    private final WeatherApiClient weatherApiClient;
    private final WeatherHistoryService weatherHistoryService;

    public WeatherFetchScheduler(WeatherApiClient weatherApiClient, WeatherHistoryService weatherHistoryService) {
        this.weatherApiClient = weatherApiClient;
        this.weatherHistoryService = weatherHistoryService;
    }

    @Scheduled(cron = "0 */5 * * * *")
    public void fetchWeather() {
        try {
            WeatherApiResponse response = weatherApiClient.getCurrentWeather();
            WeatherRecord record = WeatherRecord.from(response);
            weatherHistoryService.save(record);
            log.info("Clima almacenado: {}", record);
        } catch (Exception e) {
            log.error("Error al obtener el clima desde WeatherAPI", e);
        }
    }
}
