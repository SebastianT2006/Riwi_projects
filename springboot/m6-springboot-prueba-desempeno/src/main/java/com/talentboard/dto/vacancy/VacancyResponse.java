package com.talentboard.dto.vacancy;

/**
 * DTO usado para transportar datos entre la API y la aplicación.
 * Representa la estructura de entrada o salida para VacancyResponse.
 */

import com.talentboard.enums.VacancyStatus;
import com.talentboard.enums.WorkMode;
import java.math.BigDecimal;
import java.time.LocalDate;
public record VacancyResponse(
    Long id, String title, String description, String area,
    WorkMode workMode, BigDecimal salaryMin, BigDecimal salaryMax,
    LocalDate publishedAt, VacancyStatus status, String recruiterName
) {}
