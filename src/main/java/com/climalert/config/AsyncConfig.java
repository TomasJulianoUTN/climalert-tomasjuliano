package com.climalert.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Executor dedicado para las tareas @Async (envio de correos).
 * Se separa del hilo de los @Scheduled para que el envio de un email
 * (operacion de red, potencialmente lenta) nunca bloquee ni retrase
 * la siguiente ejecucion del cron job de alertas.
 */
@Configuration
public class AsyncConfig {

    @Bean(name = "emailTaskExecutor")
    public Executor emailTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("ClimalertEmail-");
        executor.initialize();
        return executor;
    }
}
