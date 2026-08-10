package com.lab1.dia1.dto;

import java.time.LocalDate;
import java.util.Set;

// DTO para actualizar. Si un campo llega null, MapStruct conserva el valor actual.
public record LibroUpdateDTO(
        String titulo,
        String autor,
        String isbn,
        LocalDate fechaPublicacion,
        Double precio,
        Long editorialId,
        Set<Long> generoIds
) {
}
