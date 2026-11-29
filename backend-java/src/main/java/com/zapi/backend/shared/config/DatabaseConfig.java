package com.zapi.backend.shared.config;

import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * Configuración de la conexión a MySQL.
 *
 * El backend Node.js (Prisma) usa DATABASE_URL con el formato:
 *     mysql://usuario:contraseña@host:3306/base
 * mientras que Java (JDBC) necesita:
 *     jdbc:mysql://host:3306/base   + usuario y contraseña por separado.
 *
 * Para poder reutilizar EXACTAMENTE la misma variable de entorno que Node, este bean acepta
 * los dos formatos: si la URL empieza con "mysql://" la convierte a JDBC y extrae las credenciales.
 */
@Configuration
public class DatabaseConfig {

    @Bean
    public DataSource dataSource(DataSourceProperties properties) {
        String url = properties.getUrl();

        if (url != null && url.startsWith("mysql://")) {
            JdbcSettings settings = fromPrismaUrl(url);
            properties.setUrl(settings.jdbcUrl());
            if (settings.username() != null) {
                properties.setUsername(settings.username());
            }
            if (settings.password() != null) {
                properties.setPassword(settings.password());
            }
        }

        return properties.initializeDataSourceBuilder().build();
    }

    /**
     * Convierte mysql://user:pass@host:port/db?params en jdbc:mysql://host:port/db?params.
     * Es estático y público para poder probarlo con un test unitario.
     */
    public static JdbcSettings fromPrismaUrl(String prismaUrl) {
        URI uri = URI.create(prismaUrl);

        String username = null;
        String password = null;
        String userInfo = uri.getRawUserInfo();
        if (userInfo != null) {
            int separator = userInfo.indexOf(':');
            if (separator >= 0) {
                username = decode(userInfo.substring(0, separator));
                password = decode(userInfo.substring(separator + 1));
            } else {
                username = decode(userInfo);
            }
        }

        int port = uri.getPort() == -1 ? 3306 : uri.getPort();
        String query = uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery();
        String jdbcUrl = "jdbc:mysql://" + uri.getHost() + ":" + port + uri.getRawPath() + query;

        return new JdbcSettings(jdbcUrl, username, password);
    }

    private static String decode(String value) {
        // En una URL el "+" es literal (URLDecoder lo convertiría en espacio), por eso lo protegemos.
        return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
    }

    public record JdbcSettings(String jdbcUrl, String username, String password) {
    }
}
