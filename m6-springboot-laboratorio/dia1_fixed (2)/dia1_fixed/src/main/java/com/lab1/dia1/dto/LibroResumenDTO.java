package com.lab1.dia1.dto;

import java.time.LocalDate;

public record LibroResumenDTO(
    long id,
    String titulo,
    LocalDate fechaPublicacion,
    double precio,
    String editorialNombre,
    String pais
) 
{} 
