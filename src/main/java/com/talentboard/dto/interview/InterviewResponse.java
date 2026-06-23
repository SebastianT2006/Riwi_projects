package com.talentboard.dto.interview;

/**
 * DTO usado para transportar datos entre la API y la aplicación.
 * Representa la estructura de entrada o salida para InterviewResponse.
 */

import com.talentboard.enums.InterviewResult;
import com.talentboard.enums.InterviewType;
import java.time.LocalDate;
import java.time.LocalTime;
public record InterviewResponse(
    Long id, Long applicationId, String candidateName, String interviewerName,
    LocalDate scheduledDate, LocalTime scheduledTime,
    InterviewType interviewType, InterviewResult result, String observations
) {}
