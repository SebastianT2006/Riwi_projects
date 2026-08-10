package com.riwi.m2w1.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLRestriction;

import java.util.HashSet;
import java.util.Set;

/**
 * Entidad JPA que representa un Evento.
 *
 * TASK 1 — Cambios:
 *   - Soft-delete via campo 'active' + @SQLRestriction: nunca retorna inactivos.
 *   - Relación Many-to-One obligatoria con Venue.
 *   - Relación Many-to-Many con Category (tabla intermedia: events_categories).
 */
@Entity
@Table(name = "events")
@SQLRestriction("active = true")   // filtro global: oculta automáticamente eventos inactivos
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nombre del evento: obligatorio, máx. 150 caracteres */
    @Column(nullable = false, length = 150)
    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    /** Fecha en formato YYYY-MM-DD */
    @Column(nullable = false, length = 10)
    @NotBlank(message = "La fecha es obligatoria")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "La fecha debe tener el formato YYYY-MM-DD")
    private String date;

    /** Descripción libre del evento */
    @Column(nullable = false, length = 500)
    @NotBlank(message = "La descripción es obligatoria")
    private String description;

    /**
     * TASK 1 — Soft-delete: true = activo, false = "eliminado" lógicamente.
     * @SQLRestriction garantiza que las queries filtren active = true automáticamente.
     */
    @Column(nullable = false)
    private boolean active = true;

    /**
     * TASK 1 — Relación Many-to-One obligatoria con Venue.
     * FetchType.LAZY: se carga bajo demanda (el EntityGraph lo controla en queries masivas).
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "venue_id", nullable = false)
    @NotNull(message = "El lugar es obligatorio")
    private Venue venue;

    /**
     * TASK 1 — Relación Many-to-Many con Category.
     * Tabla intermedia: events_categories con columnas event_id y category_id.
     * CascadeType.PERSIST / MERGE: al guardar un evento se gestionan sus vínculos.
     */
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "events_categories",
        joinColumns = @JoinColumn(name = "event_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<Category> categories = new HashSet<>();

    /**
     * TASK 1 — Borrado lógico: desactiva el evento en lugar de eliminarlo físicamente.
     */
    public void deactivate() {
        this.active = false;
    }
}
