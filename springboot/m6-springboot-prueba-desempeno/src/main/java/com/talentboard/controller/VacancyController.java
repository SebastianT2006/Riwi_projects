package com.talentboard.controller;

/**
 * Controlador REST de la aplicación.
 * Maneja solicitudes HTTP para VacancyController y llama a los servicios.
 */


import com.talentboard.dto.vacancy.VacancyRequest;
import com.talentboard.dto.vacancy.VacancyResponse;
import com.talentboard.enums.VacancyStatus;
import com.talentboard.repository.UserRepository;
import com.talentboard.service.VacancyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vacancies")
@RequiredArgsConstructor
public class VacancyController {

    private final VacancyService vacancyService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<VacancyResponse> create(@Valid @RequestBody VacancyRequest request,
                                                   @AuthenticationPrincipal UserDetails userDetails) {
        Long recruiterId = getUserId(userDetails);
        return ResponseEntity.status(201).body(vacancyService.create(request, recruiterId));
    }

    @GetMapping
    /**
     * Método que findAll.
     */
    public ResponseEntity<List<VacancyResponse>> findAll() {
        return ResponseEntity.ok(vacancyService.findAll());
    }

    @GetMapping("/{id}")
    /**
     * Método que findById.
     */
    public ResponseEntity<VacancyResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(vacancyService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VacancyResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody VacancyRequest request,
                                                   @AuthenticationPrincipal UserDetails userDetails) {
        Long recruiterId = getUserId(userDetails);
        return ResponseEntity.ok(vacancyService.update(id, request, recruiterId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<VacancyResponse> changeStatus(@PathVariable Long id,
                                                         @RequestParam VacancyStatus status,
                                                         @AuthenticationPrincipal UserDetails userDetails) {
        Long recruiterId = getUserId(userDetails);
        return ResponseEntity.ok(vacancyService.changeStatus(id, status, recruiterId));
    }

    /**
     * Método que getUserId.
     */
    private Long getUserId(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow()
            .getId();
    }
}
