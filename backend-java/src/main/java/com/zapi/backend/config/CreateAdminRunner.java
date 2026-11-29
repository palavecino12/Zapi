package com.zapi.backend.config;

import com.zapi.backend.entity.Role;
import com.zapi.backend.entity.User;
import com.zapi.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Crea un usuario ADMIN desde la terminal (equivalente a "npm run create:admin" de Node).
 *
 * Solo se activa con el perfil "create-admin", que además NO levanta el servidor web:
 *
 *   java -jar target/backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=create-admin
 *
 * Pide usuario y contraseña (oculta si la terminal lo permite), valida y guarda el hash BCrypt.
 */
@Component
@Profile("create-admin")
public class CreateAdminRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ConfigurableApplicationContext context;

    public CreateAdminRunner(UserRepository userRepository,
                             PasswordEncoder passwordEncoder,
                             ConfigurableApplicationContext context) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.context = context;
    }

    @Override
    public void run(String... args) throws Exception {
        int exitCode = 0;
        try {
            createAdmin();
        } catch (IllegalArgumentException | IOException ex) {
            System.err.println("\nError al crear el administrador: " + ex.getMessage());
            exitCode = 1;
        }
        int finalExitCode = exitCode;
        System.exit(SpringApplication.exit(context, () -> finalExitCode));
    }

    private void createAdmin() throws IOException {
        Console console = System.console();
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

        String username;
        String password;

        if (console != null) {
            username = console.readLine("Nombre de usuario: ");
            char[] chars = console.readPassword("Contraseña: ");
            password = chars == null ? null : new String(chars);
        } else {
            // Por ejemplo, la consola de un IDE: no se puede ocultar lo que se escribe.
            System.out.println("Aviso: esta consola no permite ocultar la contraseña.");
            System.out.print("Nombre de usuario: ");
            username = reader.readLine();
            System.out.print("Contraseña: ");
            password = reader.readLine();
        }

        username = username == null ? "" : username.trim();

        if (username.isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("El usuario y la contraseña son obligatorios.");
        }
        if (password.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres.");
        }
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Ya existe un usuario con ese nombre.");
        }

        User user = userRepository.save(new User(username, passwordEncoder.encode(password), Role.ADMIN));

        System.out.println("\nAdministrador creado correctamente.");
        System.out.println("ID: " + user.getId());
        System.out.println("Usuario: " + user.getUsername());
        System.out.println("Rol: " + user.getRole());
    }
}
