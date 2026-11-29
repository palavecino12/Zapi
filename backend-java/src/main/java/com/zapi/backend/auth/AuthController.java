package com.zapi.backend.auth;

import com.zapi.backend.auth.dto.CurrentUserResponse;
import com.zapi.backend.auth.dto.LoginRequest;
import com.zapi.backend.auth.dto.LoginResponse;
import com.zapi.backend.shared.security.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Autenticación del panel de administración.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** POST /api/auth/login (pública): devuelve el JWT y los datos del usuario. */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request.username(), request.password());
    }

    /**
     * GET /api/auth/me (requiere token): devuelve el usuario de la sesión.
     * @AuthenticationPrincipal inyecta el usuario que el JwtAuthenticationFilter guardó al validar el token.
     */
    @GetMapping("/me")
    public CurrentUserResponse me(@AuthenticationPrincipal AuthenticatedUser user) {
        return new CurrentUserResponse(authService.getCurrentUser(user.id()));
    }
}
