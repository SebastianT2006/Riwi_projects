package com.riwi.m2w1.service;

import com.riwi.m2w1.dto.EventSummaryDTO;
import com.riwi.m2w1.exceptions.ResourceNotFoundException;
import com.riwi.m2w1.models.Category;
import com.riwi.m2w1.models.Event;
import com.riwi.m2w1.models.Venue;
import com.riwi.m2w1.repositories.CategoryRepository;
import com.riwi.m2w1.repositories.EventRepository;
import com.riwi.m2w1.repositories.VenueRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Servicio para la lógica de negocio de Events.
 *
 * TASK 1 — Soft-delete: deactivate() en lugar de deleteById().
 * TASK 2 — Slice<T>: evita COUNT total; DTO plano para listados masivos.
 * TASK 3 — Filtros: ciudad, categoría, rango de fechas, capacidad.
 */
@Service
public class EventService {

    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final CategoryRepository categoryRepository;

    public EventService(EventRepository eventRepository,
                        VenueRepository venueRepository,
                        CategoryRepository categoryRepository) {
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
        this.categoryRepository = categoryRepository;
    }

    // ── CATÁLOGO (Slice + EntityGraph, sin N+1) ───────────────────────────────

    /**
     * TASK 2 — Catálogo paginado optimizado (Slice + EntityGraph).
     */
    public Slice<Event> findCatalog(Pageable pageable) {
        return eventRepository.findCatalog(pageable);
    }

    /**
     * TASK 2 — Listado como DTO plano para renders masivos.
     */
    public Slice<EventSummaryDTO> findAllSummaries(Pageable pageable) {
        return eventRepository.findAllSummaries(pageable);
    }

    // ── FILTROS AVANZADOS (TASK 3) ────────────────────────────────────────────

    /** TASK 3 — Búsqueda por ciudad (parcial, insensible) */
    public Slice<Event> findByCity(String city, Pageable pageable) {
        return eventRepository.findByCityContainingIgnoreCase(city, pageable);
    }

    /** TASK 3 — Filtro por categoría (nombre, parcial + insensible) */
    public Slice<Event> findByCategoryName(String categoryName, Pageable pageable) {
        return eventRepository.findByCategoryNameContainingIgnoreCase(categoryName, pageable);
    }

    /** TASK 3 — Rango de fechas */
    public Slice<Event> findByDateBetween(String start, String end, Pageable pageable) {
        return eventRepository.findByDateBetweenOrderByDateDesc(start, end, pageable);
    }

    /** TASK 3 — Capacidad mínima */
    public Slice<Event> findByMinCapacity(Integer minCapacity, Pageable pageable) {
        return eventRepository.findByVenueCapacityGreaterThanEqual(minCapacity, pageable);
    }

    /**
     * TASK 3 / Escenario 3 — Búsqueda combinada ciudad + categoría.
     * Acepta null en cualquiera de los dos parámetros (filtro libre).
     */
    public Slice<Event> findByCityAndCategory(String city, String categoryName, Pageable pageable) {
        return eventRepository.findByCityAndCategory(city, categoryName, pageable);
    }

    /** Búsqueda por nombre parcial */
    public Slice<Event> findByName(String name, Pageable pageable) {
        return eventRepository.findByNameContainingIgnoreCaseOrderByDateDesc(name, pageable);
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    public Event getById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evento con ID " + id + " no encontrado"));
    }

    /**
     * TASK 1 — Crear evento con venue y categories.
     * venueId y categoryIds vienen del formulario o del body REST.
     */
    @Transactional
    public Event createEvent(Event event, Long venueId, Set<Long> categoryIds) {
        event.setId(null);
        event.setActive(true);

        // Asignar Venue obligatorio
        Venue venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new ResourceNotFoundException("Lugar con ID " + venueId + " no encontrado"));
        event.setVenue(venue);

        // Asignar categorías (si existen)
        if (categoryIds != null && !categoryIds.isEmpty()) {
            Set<Category> categories = categoryIds.stream()
                    .map(catId -> categoryRepository.findById(catId)
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Categoría con ID " + catId + " no encontrada")))
                    .collect(Collectors.toSet());
            event.setCategories(categories);
        }

        return eventRepository.save(event);
    }

    @Transactional
    public Event updateEvent(Long id, Event updatedEvent, Long venueId, Set<Long> categoryIds) {
        Event existing = getById(id);
        existing.setName(updatedEvent.getName());
        existing.setDate(updatedEvent.getDate());
        existing.setDescription(updatedEvent.getDescription());

        Venue venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new ResourceNotFoundException("Lugar con ID " + venueId + " no encontrado"));
        existing.setVenue(venue);

        if (categoryIds != null) {
            Set<Category> categories = categoryIds.stream()
                    .map(catId -> categoryRepository.findById(catId)
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Categoría con ID " + catId + " no encontrada")))
                    .collect(Collectors.toSet());
            existing.setCategories(categories);
        }

        return eventRepository.save(existing);
    }

    /**
     * TASK 1 — Borrado lógico: marca el evento como inactivo.
     * @SQLRestriction lo oculta automáticamente de todas las queries.
     */
    @Transactional
    public void softDelete(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evento con ID " + id + " no encontrado"));
        event.deactivate();
        eventRepository.save(event);
    }

    /** Compatibilidad con código existente (usa soft-delete internamente) */
    @Transactional
    public void deleteById(Long id) {
        softDelete(id);
    }

    // ── Helper para AdminEventController (listado sin Slice) ─────────────────
    public Slice<Event> findAll(Pageable pageable) {
        return eventRepository.findCatalog(pageable);
    }
}
