package com.zapi.backend.shared.exception;

import org.springframework.http.HttpStatus;

/**
 * Error de negocio con un código HTTP asociado. Es el equivalente a AppError del backend Node.js.
 *
 * Los services la lanzan (por ejemplo "El producto no existe." con 404) y el
 * GlobalExceptionHandler la convierte en la respuesta JSON { "message": "..." }.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    // Métodos "fábrica" para que el código de los services sea más legible.

    public static ApiException badRequest(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }

    public static ApiException unauthorized(String message) {
        return new ApiException(HttpStatus.UNAUTHORIZED, message);
    }

    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, message);
    }

    public static ApiException conflict(String message) {
        return new ApiException(HttpStatus.CONFLICT, message);
    }
}
