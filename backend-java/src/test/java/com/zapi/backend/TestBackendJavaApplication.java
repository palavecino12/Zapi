package com.zapi.backend;

import com.zapi.backend.demo.DemoDataConfig;
import org.springframework.boot.SpringApplication;

/**
 * Ejecuta el backend COMPLETO con una base H2 en memoria y datos de demostración,
 * sin necesitar MySQL. Útil para probar el frontend o para la exposición.
 *
 *   cd backend-java
 *   ./mvnw spring-boot:test-run          (Windows: mvnw.cmd spring-boot:test-run)
 *
 * Queda escuchando en http://localhost:8080/api con el perfil "demo"
 * (ver src/test/resources/application-demo.properties y demo/DemoDataConfig).
 * Los datos se pierden al detenerlo. Está en src/test, así que NO forma parte del .jar de producción.
 */
public class TestBackendJavaApplication {

    public static void main(String[] args) {
        SpringApplication.from(BackendJavaApplication::main)
                .with(DemoDataConfig.class)
                .withAdditionalProfiles("demo")
                .run(args);
    }
}
