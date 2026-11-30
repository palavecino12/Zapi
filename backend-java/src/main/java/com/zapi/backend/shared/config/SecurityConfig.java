package com.zapi.backend.shared.config;

import com.zapi.backend.shared.security.JsonSecurityHandlers;
import com.zapi.backend.shared.security.JwtAuthenticationFilter;
import com.zapi.backend.shared.security.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuración de seguridad: qué rutas son públicas, cuáles requieren login y cuáles requieren ADMIN.
 *
 * Reemplaza a los middlewares authMiddleware + adminMiddleware de Node, pero en un único lugar:
 * leyendo este archivo se ve la política de acceso de TODA la API.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService) throws Exception {
        http
                // API REST sin cookies de sesión -> no hace falta protección CSRF.
                .csrf(AbstractHttpConfigurer::disable)
                // Usa el bean corsConfigurationSource definido abajo.
                .cors(cors -> {
                })
                // Sin sesión en el servidor: cada petición se autentica con su JWT.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Desactivamos el login por formulario y el HTTP Basic que trae Spring Security por defecto.
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(new JsonSecurityHandlers.Unauthorized())
                        .accessDeniedHandler(new JsonSecurityHandlers.Forbidden()))
                .authorizeHttpRequests(auth -> auth
                        // Preflight de CORS y página de error interna de Spring.
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        // --- AUTENTICACIÓN ---
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()

                        // --- PRODUCTOS: primero las rutas GET de admin (más específicas)... ---
                        .requestMatchers(HttpMethod.GET, "/api/products/all", "/api/products/inactive", "/api/products/active", "/api/products/code/*").hasRole("ADMIN")
                        // ...y después las públicas que usa el cliente.
                        .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/*").permitAll()

                        // --- COMPRA (cliente) y WEBHOOK (Mercado Pago) ---
                        .requestMatchers(HttpMethod.POST, "/api/sales/checkout").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/payments/webhook").permitAll()

                        // --- TODO lo demás de la API es solo para ADMIN ---
                        // (crear/editar/ocultar productos, stock, historial y estadísticas)
                        .requestMatchers("/api/**").hasRole("ADMIN")

                        .anyRequest().permitAll())
                // Nuestro filtro JWT corre antes del filtro estándar de usuario/contraseña.
                .addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * CORS: qué sitios web (orígenes) pueden llamar a la API desde el navegador.
     * Se configura con zapi.cors.allowed-origins (por defecto, FRONTEND_URL).
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(AppProperties properties) {
        List<String> origins = properties.cors() == null || properties.cors().allowedOrigins() == null
                ? List.of()
                : properties.cors().allowedOrigins().stream()
                        .map(String::trim)
                        .map(origin -> origin.endsWith("/") ? origin.substring(0, origin.length() - 1) : origin)
                        .filter(origin -> !origin.isBlank())
                        .toList();

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(false);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    /** BCrypt con costo 12, el mismo que usaba el script createAdmin de Node (bcrypt.hash(password, 12)). */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
