package com.talentboard.dto.auth;

/**
 * DTO usado para transportar datos entre la API y la aplicación.
 * Representa la estructura de entrada o salida para LoginResponse.
 */

public record LoginResponse(String token, String role, String fullName) {}
