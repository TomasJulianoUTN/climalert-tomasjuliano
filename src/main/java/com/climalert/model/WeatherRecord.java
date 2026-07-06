package com.climalert.model;

import com.climalert.dto.WeatherApiResponse;

import java.time.LocalDateTime;

/**
 * Representa una medicion climatica ya procesada, lista para
 * ser almacenada en el historial y evaluada por las reglas de alerta.
 */
public record WeatherRecord(
        String location,
        double tempC,
        int humidity,
        String condition,
        String lastUpdated,
        LocalDateTime retrievedAt
) {

    public static WeatherRecord from(WeatherApiResponse response) {
        return new WeatherRecord(
                response.location().name(),
                response.current().temp_c(),
                response.current().humidity(),
                response.current().condition().text(),
                response.current().last_updated(),
                LocalDateTime.now()
        );
    }

    public boolean isCritical(double tempThreshold, int humidityThreshold) {
        return tempC > tempThreshold && humidity > humidityThreshold;
    }
}
