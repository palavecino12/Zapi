package com.zapi.backend.shared.time;

import com.zapi.backend.shared.config.AppProperties;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Conversión entre la hora guardada en la base (UTC) y la hora del negocio (Argentina).
 *
 * ¿Por qué hace falta? Una venta hecha el 20/11 a las 22:30 en Argentina se guarda como
 * 21/11 01:30 UTC. Si agrupáramos por la fecha UTC, esa venta aparecería en el día siguiente.
 * Por eso historial y estadísticas siempre convierten a America/Argentina/Mendoza antes de agrupar.
 */
@Component
public class BusinessTime {

    private final ZoneId zone;
    private final Clock clock;

    public BusinessTime(AppProperties properties, Clock clock) {
        this.zone = properties.zoneId();
        this.clock = clock;
    }

    public ZoneId zone() {
        return zone;
    }

    /** Fecha de hoy en Argentina. */
    public LocalDate today() {
        return LocalDate.now(clock.withZone(zone));
    }

    /** Fecha (de Argentina) en la que ocurrió un instante guardado en UTC. */
    public LocalDate toBusinessDate(LocalDateTime utcDateTime) {
        return utcDateTime.atOffset(ZoneOffset.UTC).atZoneSameInstant(zone).toLocalDate();
    }

    /** Inicio (00:00 de Argentina) de una fecha, expresado en UTC para consultar la base. */
    public LocalDateTime startOfDayUtc(LocalDate businessDate) {
        return businessDate.atStartOfDay(zone).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
    }
}
