package com.zapi.backend.shared.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Conversión de la DATABASE_URL de Prisma al formato JDBC.
 */
class DatabaseConfigTest {

    @Test
    void convierteUrlDePrismaAJdbc() {
        DatabaseConfig.JdbcSettings settings =
                DatabaseConfig.fromPrismaUrl("mysql://kiosco:p%40ss%2Bword@db.example.com:3307/zapi?sslaccept=strict");

        assertThat(settings.jdbcUrl()).isEqualTo("jdbc:mysql://db.example.com:3307/zapi?sslaccept=strict");
        assertThat(settings.username()).isEqualTo("kiosco");
        assertThat(settings.password()).isEqualTo("p@ss+word");
    }

    @Test
    void usaElPuerto3306PorDefecto() {
        DatabaseConfig.JdbcSettings settings = DatabaseConfig.fromPrismaUrl("mysql://root:root@localhost/zapi");

        assertThat(settings.jdbcUrl()).isEqualTo("jdbc:mysql://localhost:3306/zapi");
    }
}
