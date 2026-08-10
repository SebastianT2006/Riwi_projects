package com.lab1.dia1.dto;



import java.time.LocalDate;
import java.util.Set;

// DTO de entrada para crear un libro. El cliente envia IDs, no entidades completas.
public record LibroCreateDTO(
        String titulo,
        String autor,
        String isbn,
        LocalDate fechaPublicacion,
        Double precio,
        Long editorialId, // El cliente solo envía el ID de la editorial
        Set<Long> generoIds // El cliente envía los IDs de los géneros
) {
}
