package com.talentboard.controller;

/**
 * Controlador REST de la aplicación.
 * Maneja solicitudes HTTP para AuthController y llama a los servicios.
 */

import com.talentboard.dto.auth.LoginRequest;
import com.talentboard.dto.auth.LoginResponse;
import com.talentboard.dto.auth.RegisterRequest;
import com.talentboard.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    @PostMapping("/login")
    /**
     * Método que login.
     */
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
    @PostMapping("/register")
    /**
     * Método que register.
     */
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(201).build();
    }
}
