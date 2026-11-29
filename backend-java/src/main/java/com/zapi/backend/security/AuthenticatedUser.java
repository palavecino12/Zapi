package com.zapi.backend.security;

import com.zapi.backend.entity.Role;

/**
 * Datos del usuario que viajan dentro del JWT y que el filtro guarda en el SecurityContext.
 * Es el equivalente a req.user = { id, role } del authMiddleware de Node.
 *
 * Los controllers lo reciben con @AuthenticationPrincipal AuthenticatedUser user.
 */
public record AuthenticatedUser(Integer id, Role role) {
}
