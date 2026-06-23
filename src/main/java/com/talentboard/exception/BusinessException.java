package com.talentboard.exception;

/**
 * Excepción personalizada para errores del dominio o de negocio.
 * Se usa para enviar mensajes claros cuando ocurre un problema.
 */

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BusinessException extends RuntimeException {
    public BusinessException(String message) { super(message); }
}
