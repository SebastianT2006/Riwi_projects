package com.talentboard.exception;

/**
 * Excepción personalizada para errores del dominio o de negocio.
 * Se usa para enviar mensajes claros cuando ocurre un problema.
 */

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) { super(message); }
}
