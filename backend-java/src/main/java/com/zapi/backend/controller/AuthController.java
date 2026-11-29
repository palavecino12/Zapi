package com.zapi.backend.controller;

import com.zapi.backend.dto.auth.CurrentUserResponse;
import com.zapi.backend.dto.auth.LoginRequest;
import com.zapi.backend.dto.auth.LoginResponse;
import com.zapi.backend.security.AuthenticatedUser;
import com.zapi.backend.service.AuthService;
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
