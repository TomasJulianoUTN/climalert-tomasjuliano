package com.climalert.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Mapea la respuesta del endpoint /current.json de WeatherAPI.
 * Solo se mapean los campos que el sistema necesita.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record WeatherApiResponse(Location location, Current current) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Location(String name, String region, String country) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Current(double temp_c, int humidity, Condition condition, String last_updated) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Condition(String text) {
    }
}
