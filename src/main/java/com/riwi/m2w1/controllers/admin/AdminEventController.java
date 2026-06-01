package com.riwi.m2w1.controllers.admin;

import com.riwi.m2w1.models.Category;
import com.riwi.m2w1.models.Event;
import com.riwi.m2w1.service.CategoryService;
import com.riwi.m2w1.service.EventService;
import com.riwi.m2w1.service.VenueService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Controlador MVC (Thymeleaf) para Eventos.
 *
 * TASK 3 — Filtros de búsqueda: ciudad y categoría.
 * TASK 4 — Navegación paginada (Anterior/Siguiente) con Slice.
 *           Los filtros se preservan en la URL (Escenario 3).
 */
@Controller
@RequestMapping("/admin/events")
public class AdminEventController {

    private final EventService eventService;
    private final VenueService venueService;
    private final CategoryService categoryService;

    public AdminEventController(EventService eventService,
                                VenueService venueService,
                                CategoryService categoryService) {
        this.eventService = eventService;
        this.venueService = venueService;
        this.categoryService = categoryService;
    }

    /**
     * TASK 3/4 — Listado con filtros y paginación Slice.
     * Los parámetros city y categoryName son opcionales; se preservan en la URL.
     */
    @GetMapping
    public String listEvents(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String categoryName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        Slice<Event> slice = eventService.findByCityAndCategory(city, categoryName, pageable);

        model.addAttribute("events", slice.getContent());
        model.addAttribute("currentSlice", slice);
        model.addAttribute("currentPage", page);
        model.addAttribute("hasPrevious", slice.hasPrevious());
        model.addAttribute("hasNext", slice.hasNext());
        // Parámetros de filtro para preservar en la URL
        model.addAttribute("filterCity", city != null ? city : "");
        model.addAttribute("filterCategory", categoryName != null ? categoryName : "");
        model.addAttribute("categories", categoryService.findAll());

        return "admin/events/list";
    }

    @GetMapping("/new")
    public String newEventForm(Model model) {
        model.addAttribute("event", new Event());
        model.addAttribute("venues", venueService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        return "admin/events/form";
    }

    @GetMapping("/edit/{id}")
    public String editEventForm(@PathVariable Long id, Model model) {
        Event event = eventService.getById(id);
        model.addAttribute("event", event);
        model.addAttribute("venues", venueService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        return "admin/events/form";
    }

    /**
     * TASK 1 — Guarda evento con venue y categorías.
     * Patrón PRG: redirige al listado.
     */
    @PostMapping("/save")
    public String saveEvent(
            @ModelAttribute Event event,
            @RequestParam Long venueId,
            @RequestParam(required = false) List<Long> categoryIds) {

        Set<Long> catIds = categoryIds != null ? new HashSet<>(categoryIds) : new HashSet<>();

        if (event.getId() != null) {
            eventService.updateEvent(event.getId(), event, venueId, catIds);
        } else {
            eventService.createEvent(event, venueId, catIds);
        }
        return "redirect:/admin/events";
    }

    /**
     * TASK 1 — Soft-delete desde la vista admin.
     */
    @PostMapping("/delete/{id}")
    public String deleteEvent(@PathVariable Long id) {
        eventService.softDelete(id);
        return "redirect:/admin/events";
    }
}
