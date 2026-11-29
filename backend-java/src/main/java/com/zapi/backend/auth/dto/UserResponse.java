package com.zapi.backend.auth.dto;

import com.zapi.backend.users.Role;
import com.zapi.backend.users.User;

/**
 * Datos PÚBLICOS de un usuario (nunca se devuelve el hash de la contraseña).
 */
public record UserResponse(Integer id, String username, Role role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getRole());
    }
}
