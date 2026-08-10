package com.talentboard.dto.interview;

/**
 * DTO usado para transportar datos entre la API y la aplicación.
 * Representa la estructura de entrada o salida para InterviewRequest.
 */

import com.talentboard.enums.InterviewType;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
public record InterviewRequest(
    @NotNull Long applicationId,
    @NotNull Long interviewerId,
    @NotNull @FutureOrPresent LocalDate scheduledDate,
    @NotNull LocalTime scheduledTime,
    @NotNull InterviewType interviewType,
    String observations
) {}
