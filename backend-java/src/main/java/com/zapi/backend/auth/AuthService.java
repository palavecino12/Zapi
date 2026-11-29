package com.zapi.backend.auth;

import com.zapi.backend.auth.dto.LoginResponse;
import com.zapi.backend.auth.dto.UserResponse;
import com.zapi.backend.users.User;
import com.zapi.backend.shared.exception.ApiException;
import com.zapi.backend.users.UserRepository;
import com.zapi.backend.shared.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Login y sesión del panel de administración (equivale a modules/auth/service.ts).
 */
@Service
@Transactional(readOnly = true)
public class AuthService {

    // Mismo mensaje para "usuario inexistente", "inactivo" y "contraseña incorrecta":
    // así no se revela qué usuarios existen.
    private static final String INVALID_CREDENTIALS = "Usuario o contraseña incorrectos";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Valida usuario y contraseña y genera el JWT -> POST /api/auth/login
     */
    public LoginResponse login(String username, String password) {
        // Busca al usuario (el nombre se recorta como hacía Zod con .trim()).
        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> ApiException.unauthorized(INVALID_CREDENTIALS));

        // Comprueba que esté activo.
        if (!user.isActive()) {
            throw ApiException.unauthorized(INVALID_CREDENTIALS);
        }

        // Compara la contraseña con el hash BCrypt guardado (compatible con bcryptjs de Node).
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw ApiException.unauthorized(INVALID_CREDENTIALS);
        }

        String token = jwtService.generateToken(user.getId(), user.getRole());

        // Devuelve solo información pública.
        return new LoginResponse(token, UserResponse.from(user));
    }

    /**
     * Datos del usuario de la sesión actual -> GET /api/auth/me
     * El id viene del JWT ya validado por el filtro de seguridad.
     */
    public UserResponse getCurrentUser(Integer userId) {
        User user = userRepository.findById(userId)
                .filter(User::isActive)
                .orElseThrow(() -> ApiException.unauthorized("Sesión inválida o usuario inactivo"));

        return UserResponse.from(user);
    }
}
