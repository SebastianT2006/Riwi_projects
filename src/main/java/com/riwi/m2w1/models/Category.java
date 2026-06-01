package com.riwi.m2w1.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * TASK 1 — Nueva entidad de clasificación.
 * Ejemplos: Conciertos, Talleres, Conferencias, Deportes, Gastronomía, Festivales, Teatro.
 */
@Entity
@Table(name = "categories")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nombre de la categoría, único */
    @Column(nullable = false, length = 100, unique = true)
    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    /** Descripción opcional de la categoría */
    @Column(length = 300)
    private String description;
}
