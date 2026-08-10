package com.riwi.m2w1.dto;

/**
 * TASK 2 — Record EventSummaryDTO para listados masivos.
 *
 * Proyección plana: evita cargar entidades pesadas (Event completo con relaciones).
 * Constructor usado en la consulta JPQL de EventRepository#findAllSummaries.
 *
 * @param id         ID del evento
 * @param name       Nombre del evento
 * @param date       Fecha (YYYY-MM-DD)
 * @param venueName  Nombre del lugar
 * @param city       Ciudad del lugar
 */
public record EventSummaryDTO(
    Long id,
    String name,
    String date,
    String venueName,
    String city
) {}
