package com.zapi.backend.entity;

/**
 * Roles de las personas que administran el kiosco (ENUM `User.role` en MySQL).
 * ADMIN    -> puede gestionar productos, stock, historial y estadísticas.
 * EMPLOYEE -> puede iniciar sesión, pero no accede a las rutas de administración.
 */
public enum Role {
    ADMIN,
    EMPLOYEE
}
