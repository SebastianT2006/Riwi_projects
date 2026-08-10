package com.talentboard.dto.auth;

/**
 * DTO usado para transportar datos entre la API y la aplicación.
 * Representa la estructura de entrada o salida para LoginRequest.
 */

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
