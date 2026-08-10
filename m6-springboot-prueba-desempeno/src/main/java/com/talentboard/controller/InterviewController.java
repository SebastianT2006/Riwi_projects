package com.talentboard.controller;

/**
 * Controlador REST de la aplicación.
 * Maneja solicitudes HTTP para InterviewController y llama a los servicios.
 */

import com.talentboard.dto.interview.InterviewRequest;
import com.talentboard.dto.interview.InterviewResponse;
import com.talentboard.enums.InterviewResult;
import com.talentboard.service.InterviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
public class InterviewController {
    private final InterviewService interviewService;
    @PostMapping
    /**
     * Método que schedule.
     */
    public ResponseEntity<InterviewResponse> schedule(@Valid @RequestBody InterviewRequest request) {
        return ResponseEntity.status(201).body(interviewService.schedule(request));
    }
    @GetMapping
    /**
     * Método que findAll.
     */
    public ResponseEntity<List<InterviewResponse>> findAll() {
        return ResponseEntity.ok(interviewService.findAll());
    }
    @GetMapping("/application/{applicationId}")
    /**
     * Método que byApplication.
     */
    public ResponseEntity<List<InterviewResponse>> byApplication(@PathVariable Long applicationId) {
        return ResponseEntity.ok(interviewService.findByApplication(applicationId));
    }
    @PatchMapping("/{id}/result")
    public ResponseEntity<InterviewResponse> updateResult(@PathVariable Long id,
                                                           @RequestParam InterviewResult result,
                                                           @RequestParam(required = false) String observations) {
        return ResponseEntity.ok(interviewService.updateResult(id, result, observations));
    }
}
