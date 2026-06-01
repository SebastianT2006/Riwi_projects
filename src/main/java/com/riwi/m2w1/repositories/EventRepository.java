package com.riwi.m2w1.repositories;

import com.riwi.m2w1.dto.EventSummaryDTO;
import com.riwi.m2w1.models.Event;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repositorio JPA para Event.
 *
 * TASK 2 — Ingeniería de rendimiento:
 *   - Slice<T>: evita el COUNT total, mejora la latencia en catálogos grandes.
 *   - @EntityGraph: resuelve N+1 cargando venue y categories en un solo JOIN.
 *   - EventSummaryDTO: proyección plana con constructor JPQL.
 *
 * TASK 3 — Motor de búsqueda avanzado:
 *   - findByCityContainingIgnoreCase: búsqueda parcial + insensible por ciudad.
 *   - findByCategoryId: filtra por categoría.
 *   - findByDateBetween: rango de fechas.
 *   - findByVenueCapacityGreaterThanEqual: capacidad mínima.
 */
@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    // ── TASK 2: catálogo optimizado con Slice + EntityGraph ──────────────────

    /**
     * Listado masivo del catálogo: EntityGraph carga venue + categories en un
     * único JOIN (resuelve N+1). Retorna Slice para evitar COUNT. Ordenado DESC.
     */
    @EntityGraph(attributePaths = {"venue", "categories"})
    @Query("SELECT e FROM Event e ORDER BY e.date DESC")
    Slice<Event> findCatalog(Pageable pageable);

    /**
     * TASK 2 — Listado como DTO plano (Record EventSummaryDTO).
     * Constructor JPQL: nunca carga entidades pesadas para listados masivos.
     */
    @Query("""
           SELECT new com.riwi.m2w1.dto.EventSummaryDTO(
               e.id, e.name, e.date, v.name, v.city
           )
           FROM Event e
           JOIN e.venue v
           ORDER BY e.date DESC
           """)
    Slice<EventSummaryDTO> findAllSummaries(Pageable pageable);

    // ── TASK 3: filtros avanzados (OrderByDateDesc) ──────────────────────────

    /**
     * TASK 3/Escenario 6 — Búsqueda parcial e insensible por ciudad.
     */
    @EntityGraph(attributePaths = {"venue", "categories"})
    @Query("""
           SELECT e FROM Event e
           JOIN e.venue v
           WHERE LOWER(v.city) LIKE LOWER(CONCAT('%', :city, '%'))
           ORDER BY e.date DESC
           """)
    Slice<Event> findByCityContainingIgnoreCase(@Param("city") String city, Pageable pageable);

    /**
     * TASK 3 — Filtrar por categoría (ID).
     */
    @EntityGraph(attributePaths = {"venue", "categories"})
    @Query("""
           SELECT e FROM Event e
           JOIN e.categories c
           WHERE c.id = :categoryId
           ORDER BY e.date DESC
           """)
    Slice<Event> findByCategoryId(@Param("categoryId") Long categoryId, Pageable pageable);

    /**
     * TASK 3 — Filtrar por nombre de categoría (parcial, insensible).
     * Escenario 6: buscar "rock" encuentra categoría "Conciertos de Rock".
     */
    @EntityGraph(attributePaths = {"venue", "categories"})
    @Query("""
           SELECT e FROM Event e
           JOIN e.categories c
           WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :categoryName, '%'))
           ORDER BY e.date DESC
           """)
    Slice<Event> findByCategoryNameContainingIgnoreCase(
            @Param("categoryName") String categoryName, Pageable pageable);

    /**
     * TASK 3 — Rango de fechas (YYYY-MM-DD como String).
     */
    @EntityGraph(attributePaths = {"venue", "categories"})
    Slice<Event> findByDateBetweenOrderByDateDesc(String startDate, String endDate, Pageable pageable);

    /**
     * TASK 3 — Capacidad mínima del venue.
     */
    @EntityGraph(attributePaths = {"venue", "categories"})
    @Query("""
           SELECT e FROM Event e
           JOIN e.venue v
           WHERE v.capacity >= :minCapacity
           ORDER BY e.date DESC
           """)
    Slice<Event> findByVenueCapacityGreaterThanEqual(
            @Param("minCapacity") Integer minCapacity, Pageable pageable);

    /**
     * Búsqueda combinada: ciudad + categoría (ambos opcionales via JPQL condicional).
     */
    @EntityGraph(attributePaths = {"venue", "categories"})
    @Query("""
           SELECT DISTINCT e FROM Event e
           JOIN e.venue v
           LEFT JOIN e.categories c
           WHERE (:city IS NULL OR LOWER(v.city) LIKE LOWER(CONCAT('%', :city, '%')))
             AND (:categoryName IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :categoryName, '%')))
           ORDER BY e.date DESC
           """)
    Slice<Event> findByCityAndCategory(
            @Param("city") String city,
            @Param("categoryName") String categoryName,
            Pageable pageable);

    /** Búsqueda por nombre parcial (herencia del M2W1) */
    @EntityGraph(attributePaths = {"venue", "categories"})
    Slice<Event> findByNameContainingIgnoreCaseOrderByDateDesc(String name, Pageable pageable);
}
