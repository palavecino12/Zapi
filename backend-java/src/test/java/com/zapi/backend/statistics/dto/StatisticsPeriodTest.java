package com.zapi.backend.statistics.dto;

import com.zapi.backend.shared.exception.ApiException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StatisticsPeriodTest {

    @Test
    void conviertePeriodosValidos() {
        assertThat(StatisticsPeriod.from("day")).isEqualTo(StatisticsPeriod.DAY);
        assertThat(StatisticsPeriod.from("WEEK")).isEqualTo(StatisticsPeriod.WEEK);
        assertThat(StatisticsPeriod.from(" month ")).isEqualTo(StatisticsPeriod.MONTH);
        assertThat(StatisticsPeriod.from("year").value()).isEqualTo("year");
    }

    @Test
    void sinPeriodoUsaLaSemana() {
        assertThat(StatisticsPeriod.from(null)).isEqualTo(StatisticsPeriod.WEEK);
        assertThat(StatisticsPeriod.from("")).isEqualTo(StatisticsPeriod.WEEK);
    }

    @Test
    void periodoDesconocidoEsUnError400() {
        assertThatThrownBy(() -> StatisticsPeriod.from("decade"))
                .isInstanceOf(ApiException.class)
                .hasMessage("El período debe ser day, week, month o year");
    }
}
