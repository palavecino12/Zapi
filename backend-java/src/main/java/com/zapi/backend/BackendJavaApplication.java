package com.zapi.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

import java.util.TimeZone;

/**
 * Punto de entrada del backend Java de Zapi.
 *
 * @SpringBootApplication activa la autoconfiguración y el escaneo de componentes
 * (@RestController, @Service, @Repository, @Configuration...) dentro de com.zapi.backend.
 * @ConfigurationPropertiesScan registra las clases @ConfigurationProperties (ver config/AppProperties).
 *
 * Excluimos UserDetailsServiceAutoConfiguration porque los usuarios se validan con nuestro propio
 * login + JWT; si no, Spring Security crearía un usuario "user" con una contraseña aleatoria.
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@ConfigurationPropertiesScan
public class BackendJavaApplication {

    /*
     * Prisma (el ORM del backend Node.js) guarda TODAS las fechas en UTC dentro de columnas DATETIME.
     * Fijamos la zona horaria de la JVM en UTC para que Hibernate y el driver de MySQL lean y
     * escriban exactamente esos valores, sin correrlos 3 horas. La conversión a la hora de
     * Argentina se hace explícitamente en los services (historial y estadísticas).
     *
     * Está en un bloque static para que también se aplique en los tests, que cargan esta clase
     * sin pasar por main().
     */
    static {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    public static void main(String[] args) {
        SpringApplication.run(BackendJavaApplication.class, args);
    }
}
