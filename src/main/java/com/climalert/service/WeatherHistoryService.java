package com.climalert.service;

import com.climalert.model.WeatherRecord;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Guarda el historial de mediciones climaticas en memoria.
 * CopyOnWriteArrayList porque hay un solo hilo que escribe (el scheduler
 * de fetch, cada 5 minutos) y otro que lee (el scheduler de alertas,
 * cada 1 minuto), evitando ConcurrentModificationException sin necesidad
 * de sincronizar manualmente.
 */
@Service
public class WeatherHistoryService {

    private final List<WeatherRecord> history = new CopyOnWriteArrayList<>();

    public void save(WeatherRecord record) {
        history.add(record);
    }

    public Optional<WeatherRecord> getLast() {
        if (history.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(history.get(history.size() - 1));
    }

    public List<WeatherRecord> getHistory() {
        return List.copyOf(history);
    }
}
