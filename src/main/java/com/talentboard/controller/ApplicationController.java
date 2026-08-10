package com.talentboard.controller;

/**
 * Controlador REST de la aplicación.
 * Maneja solicitudes HTTP para ApplicationController y llama a los servicios.
 */


import com.talentboard.dto.application.ApplicationRequest;
import com.talentboard.dto.application.ApplicationResponse;
import com.talentboard.enums.ApplicationStatus;
import com.talentboard.repository.UserRepository;
import com.talentboard.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Controlador REST para las solicitudes de aplicación a vacantes.
 *
 * Aquí se exponen los endpoints que permiten a los candidatos crear solicitudes,
 * ver sus propias aplicaciones, consultar aplicaciones de una vacante y cambiar el estado.
 */
@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {
    private final ApplicationService applicationService;
    private final UserRepository userRepository;

    /**
     * Crea una nueva aplicación para la vacante solicitada.
     *
     * @param request datos de la aplicación (vacante, mensaje, etc.)
     * @param userDetails usuario autenticado extraído del token JWT
     * @return la aplicación creada con todos sus datos
     */
    @PostMapping
    public ResponseEntity<ApplicationResponse> apply(@Valid @RequestBody ApplicationRequest request,
                                                     @AuthenticationPrincipal UserDetails userDetails) {
        // Extrae el id del candidato desde el email del usuario autenticado
        Long candidateId = getUserId(userDetails);
        // Llama al servicio para guardar la aplicación y devuelve HTTP 201 Created
        return ResponseEntity.status(201).body(applicationService.apply(request, candidateId));
    }

    /**
     * Devuelve todas las aplicaciones del candidato que está autenticado.
     *
     * Este endpoint es para que el candidato vea solo sus propias solicitudes.
     */
    @GetMapping("/my")
    /**
     * Método que myApplications.
     */
    public ResponseEntity<List<ApplicationResponse>> myApplications(@AuthenticationPrincipal UserDetails userDetails) {
        Long candidateId = getUserId(userDetails);
        return ResponseEntity.ok(applicationService.findByCandidate(candidateId));
    }

    /**
     * Devuelve todas las aplicaciones para una vacante específica.
     *
     * Normalmente lo usa un reclutador o administrador para ver quién aplicó a una vacante.
     */
    @GetMapping("/vacancy/{vacancyId}")
    /**
     * Método que byVacancy.
     */
    public ResponseEntity<List<ApplicationResponse>> byVacancy(@PathVariable Long vacancyId) {
        return ResponseEntity.ok(applicationService.findByVacancy(vacancyId));
    }

    /**
     * Actualiza el estado de una aplicación existente.
     *
     * Se usa para cambiar el estado de una aplicación a valores como PENDING, APPROVED, REJECTED, etc.
     */
    @PatchMapping("/{id}/status")
    /**
     * Método que updateStatus.
     */
    public ResponseEntity<ApplicationResponse> updateStatus(@PathVariable Long id, @RequestParam ApplicationStatus status) {
        return ResponseEntity.ok(applicationService.updateStatus(id, status));
    }

    /**
     * Busca el id del usuario autenticado usando su email.
     *
     * UserDetails proporciona el username que en esta app es el email.
     */
    /**
     * Método que getUserId.
     */
    private Long getUserId(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow()
            .getId();
    }
}
