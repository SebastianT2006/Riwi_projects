package com.talentboard.dto.application;

/**
 * DTO usado para transportar datos entre la API y la aplicación.
 * Representa la estructura de entrada o salida para ApplicationRequest.
 */

import jakarta.validation.constraints.NotNull;
public record ApplicationRequest(@NotNull Long vacancyId) {}
