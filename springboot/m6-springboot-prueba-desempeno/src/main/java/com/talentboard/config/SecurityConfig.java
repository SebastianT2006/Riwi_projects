package com.talentboard.config;

/**
 * Configuración de Spring para SecurityConfig.
 * Define beans y reglas que controlan el comportamiento de la aplicación.
 */


import com.talentboard.security.JwtFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    @Bean
    /**
     * Método que securityFilterChain.
     */
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/api-docs/**").permitAll()
                .requestMatchers("/", "/index.html", "/css/**", "/js/**", "/favicon.ico").permitAll()

                // Vacancy: anyone authenticated can read
                .requestMatchers(HttpMethod.GET, "/api/vacancies/**").authenticated()
                // Vacancy: only RECRUITER and ADMIN can create/update
                .requestMatchers(HttpMethod.POST, "/api/vacancies/**").hasAnyRole("RECRUITER", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/vacancies/**").hasAnyRole("RECRUITER", "ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/vacancies/**").hasAnyRole("RECRUITER", "ADMIN")

                // Applications: candidates apply, recruiters/admin view all
                .requestMatchers(HttpMethod.POST, "/api/applications/**").hasRole("CANDIDATE")
                .requestMatchers("/api/applications/my").hasRole("CANDIDATE")
                .requestMatchers("/api/applications/vacancy/**").hasAnyRole("RECRUITER", "ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/applications/**").hasAnyRole("RECRUITER", "ADMIN")

                // Interviews: only recruiters and admins
                .requestMatchers("/api/interviews/**").hasAnyRole("RECRUITER", "ADMIN")

                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    /**
     * Método que passwordEncoder.
     */
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    /**
     * Método que authenticationManager.
     */
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
