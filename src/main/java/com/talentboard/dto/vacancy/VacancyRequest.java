package com.talentboard.dto.vacancy;

/**
 * DTO usado para transportar datos entre la API y la aplicación.
 * Representa la estructura de entrada o salida para VacancyRequest.
 */

import com.talentboard.enums.WorkMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
public record VacancyRequest(
    @NotBlank String title,
    @NotBlank String description,
    @NotBlank String area,
    @NotNull WorkMode workMode,
    BigDecimal salaryMin,
    BigDecimal salaryMax
) {}
