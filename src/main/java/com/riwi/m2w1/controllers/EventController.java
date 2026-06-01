package com.riwi.m2w1.controllers;

import com.riwi.m2w1.dto.EventSummaryDTO;
import com.riwi.m2w1.models.Event;
import com.riwi.m2w1.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

/**
 * Controlador REST para Eventos.
 *
 * TASK 2 — Usa Slice<EventSummaryDTO> (Records) en listados masivos.
 * TASK 3 — Filtros: ciudad, categoría, fechas, capacidad.
 * TASK 4 — Swagger actualizado con @Operation y @Parameter descriptivos.
 */
@RestController
@RequestMapping("/api/events")
@Tag(name = "Eventos", description = """
        CRUD de eventos con soporte para:
        - Soft-delete (borrado lógico via campo 'active'; @SQLRestriction oculta inactivos).
        - Paginación con Slice<T> (sin COUNT total).
        - Listados optimizados con Record EventSummaryDTO.
        - Filtros: ciudad, categoría, rango de fechas, capacidad mínima.
        """)
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    // ── POST /api/events ──────────────────────────────────────────────────────
    @Operation(
        summary = "Crear un evento",
        description = "Persiste un nuevo evento vinculado obligatoriamente a un Venue y opcionalmente a categorías."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Evento creado con relaciones."),
        @ApiResponse(responseCode = "400", description = "Datos inválidos.",
                     content = @Content(examples = @ExampleObject(
                         value = "{\"message\":\"Datos inválidos.\",\"errors\":{\"name\":\"El nombre es obligatorio\"}}"
                     )))
    })
    @PostMapping
    public ResponseEntity<Event> createEvent(
            @Valid @RequestBody Event event,
            @Parameter(description = "ID del Venue obligatorio") @RequestParam Long venueId,
            @Parameter(description = "IDs de categorías (opcional)") @RequestParam(required = false) Set<Long> categoryIds) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eventService.createEvent(event, venueId, categoryIds));
    }

    // ── GET /api/events (Slice + DTO) ─────────────────────────────────────────
    @Operation(
        summary = "Catálogo de eventos (Slice + Record EventSummaryDTO)",
        description = """
                Retorna un Slice<EventSummaryDTO> con campos aplanados: nombre, fecha, lugar, ciudad.
                Usa Slice en lugar de Page para evitar el COUNT total (mejor latencia con 200+ registros).
                Los eventos con 'active = false' son filtrados automáticamente por @SQLRestriction.
                Ordenado por fecha descendente.
                """
    )
    @GetMapping
    public ResponseEntity<Slice<EventSummaryDTO>> getAllEvents(
            @ParameterObject
            @PageableDefault(size = 10, sort = "date", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(eventService.findAllSummaries(pageable));
    }

    // ── GET /api/events/search ────────────────────────────────────────────────
    @Operation(summary = "Buscar eventos por nombre", description = "Búsqueda parcial e insensible. Ej: /search?name=rock")
    @GetMapping("/search")
    public ResponseEntity<Slice<Event>> searchByName(
            @Parameter(description = "Fragmento del nombre") @RequestParam String name,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(eventService.findByName(name, pageable));
    }

    // ── GET /api/events/by-city ────────────────────────────────────────────────
    @Operation(
        summary = "Filtrar por ciudad",
        description = "Búsqueda parcial e insensible. Escenario 6: buscar 'bog' encuentra 'Bogotá'."
    )
    @Parameter(name = "city", description = "Ciudad o fragmento de ciudad. Ej: bog, Medellín", example = "bog")
    @GetMapping("/by-city")
    public ResponseEntity<Slice<Event>> findByCity(
            @RequestParam String city,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(eventService.findByCity(city, pageable));
    }

    // ── GET /api/events/by-category ────────────────────────────────────────────
    @Operation(
        summary = "Filtrar por categoría",
        description = "Búsqueda por nombre de categoría (parcial e insensible). Ej: 'rock' encuentra 'Conciertos de Rock'."
    )
    @GetMapping("/by-category")
    public ResponseEntity<Slice<Event>> findByCategory(
            @Parameter(description = "Nombre o fragmento de categoría") @RequestParam String categoryName,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(eventService.findByCategoryName(categoryName, pageable));
    }

    // ── GET /api/events/by-date ────────────────────────────────────────────────
    @Operation(summary = "Filtrar por rango de fechas", description = "Parámetros: startDate y endDate en formato YYYY-MM-DD.")
    @GetMapping("/by-date")
    public ResponseEntity<Slice<Event>> findByDate(
            @Parameter(description = "Fecha inicio YYYY-MM-DD") @RequestParam String startDate,
            @Parameter(description = "Fecha fin YYYY-MM-DD") @RequestParam String endDate,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(eventService.findByDateBetween(startDate, endDate, pageable));
    }

    // ── GET /api/events/by-capacity ────────────────────────────────────────────
    @Operation(summary = "Filtrar por capacidad mínima del Venue")
    @GetMapping("/by-capacity")
    public ResponseEntity<Slice<Event>> findByCapacity(
            @Parameter(description = "Capacidad mínima") @RequestParam Integer minCapacity,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(eventService.findByMinCapacity(minCapacity, pageable));
    }

    // ── GET /api/events/filter ─────────────────────────────────────────────────
    @Operation(
        summary = "Filtro combinado: ciudad + categoría",
        description = """
                Escenario 3: combinación de filtros ciudad + categoría con paginación Slice.
                Los parámetros son opcionales; si se omiten retorna todos los eventos activos.
                Los filtros se mantienen en la URL al navegar entre páginas (ver /admin/events).
                """
    )
    @GetMapping("/filter")
    public ResponseEntity<Slice<Event>> filter(
            @Parameter(description = "Ciudad o fragmento") @RequestParam(required = false) String city,
            @Parameter(description = "Categoría o fragmento") @RequestParam(required = false) String categoryName,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(eventService.findByCityAndCategory(city, categoryName, pageable));
    }

    // ── GET /api/events/{id} ──────────────────────────────────────────────────
    @Operation(summary = "Obtener evento por ID")
    @GetMapping("/{id}")
    public ResponseEntity<Event> getById(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getById(id));
    }

    // ── PUT /api/events/{id} ──────────────────────────────────────────────────
    @Operation(summary = "Actualizar evento por ID")
    @PutMapping("/{id}")
    public ResponseEntity<Event> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody Event updatedEvent,
            @RequestParam Long venueId,
            @RequestParam(required = false) Set<Long> categoryIds) {
        return ResponseEntity.ok(eventService.updateEvent(id, updatedEvent, venueId, categoryIds));
    }

    // ── DELETE /api/events/{id} ───────────────────────────────────────────────
    @Operation(
        summary = "Borrar evento (soft-delete)",
        description = """
                TASK 1 — Borrado lógico: el evento NO se elimina físicamente.
                El campo 'active' se actualiza a false. @SQLRestriction garantiza que
                las consultas posteriores nunca retornen este registro.
                Devuelve 204 No Content.
                """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Evento desactivado (soft-delete)."),
        @ApiResponse(responseCode = "404", description = "Evento no encontrado.")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        eventService.softDelete(id);
        return ResponseEntity.noContent().build();
    }
}
