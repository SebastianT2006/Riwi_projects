package com.talentboard.controller;

/**
 * Controlador REST de la aplicación.
 * Maneja solicitudes HTTP para UserController y llama a los servicios.
 */


import com.talentboard.entity.User;
import com.talentboard.enums.Role;
import com.talentboard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserRepository userRepository;

    public record InterviewerDto(Long id, String fullName, String role) {}

    @GetMapping("/interviewers")
    /**
     * Método que getInterviewers.
     */
    public ResponseEntity<List<InterviewerDto>> getInterviewers() {
        List<InterviewerDto> interviewers = userRepository.findAll().stream()
            .filter(u -> u.getRole() == Role.RECRUITER || u.getRole() == Role.ADMIN)
            .map(u -> new InterviewerDto(u.getId(), u.getFullName(), u.getRole().name()))
            .toList();
        return ResponseEntity.ok(interviewers);
    }
}
