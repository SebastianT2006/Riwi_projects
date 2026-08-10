package com.talentboard.dto.application;

/**
 * DTO usado para transportar datos entre la API y la aplicación.
 * Representa la estructura de entrada o salida para ApplicationResponse.
 */

import com.talentboard.enums.ApplicationStatus;
import java.time.LocalDate;
public record ApplicationResponse(
    Long id, Long vacancyId, String vacancyTitle,
    String candidateName, LocalDate appliedAt,
    ApplicationStatus status, String observations
) {}
