package com.zapi.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Verifica que el contexto de Spring arranque correctamente (todas las clases se pueden crear
 * y conectar entre sí). Usa el perfil "test" (base H2 en memoria).
 */
@SpringBootTest
@ActiveProfiles("test")
class BackendJavaApplicationTests {

    @Test
    void contextLoads() {
    }

}
