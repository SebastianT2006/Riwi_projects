package com.talentboard.service;

/**
 * Servicio que contiene la lógica de negocio para AuthService.
 * Valida datos, consulta repositorios y transforma entidades en respuestas.
 */


import com.talentboard.dto.auth.LoginRequest;
import com.talentboard.dto.auth.LoginResponse;
import com.talentboard.dto.auth.RegisterRequest;
import com.talentboard.entity.User;
import com.talentboard.enums.Role;
import com.talentboard.exception.BusinessException;
import com.talentboard.repository.UserRepository;
import com.talentboard.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    /**
     * Método que login.
     */
public LoginResponse login(LoginRequest request) {

    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            request.email(),
            request.password()
        )
    );

    User user = userRepository.findByEmail(request.email())
        .orElseThrow(() -> new BusinessException("User not found"));

    String token = jwtService.generateToken(
        user.getEmail(),
        user.getRole().name()
    );

    return new LoginResponse(
        token,
        user.getRole().name(),
        user.getFullName()
    );
}

    /**
     * Método que register.
     */
    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException("Email already registered");
        }

        User user = User.builder()
            .email(request.email())
            .passwordHash(passwordEncoder.encode(request.password()))
            .fullName(request.fullName())
            .role(request.role() != null ? request.role() : Role.CANDIDATE)
            .isActive(true)
            .build();

        userRepository.save(user);
    }
}
