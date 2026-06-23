package com.talentboard.config;

/**
 * Configuración de Spring para JwtConfig.
 * Define beans y reglas que controlan el comportamiento de la aplicación.
 */

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
@Configuration
@ConfigurationProperties(prefix = "jwt")
@Getter @Setter
public class JwtConfig {
    private String secret;
    private long expiration;
}
