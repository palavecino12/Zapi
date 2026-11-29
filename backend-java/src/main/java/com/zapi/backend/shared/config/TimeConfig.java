package com.zapi.backend.shared.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Expone un Clock (reloj) como bean.
 *
 * Los services piden la hora actual a este reloj en vez de llamar a LocalDate.now() directamente.
 * Así, en los tests podemos usar un reloj fijo (por ejemplo "20/11/2026 a las 15 hs") y verificar
 * que "hoy", "últimos 7 días" o "este mes" se calculen bien.
 */
@Configuration
public class TimeConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
