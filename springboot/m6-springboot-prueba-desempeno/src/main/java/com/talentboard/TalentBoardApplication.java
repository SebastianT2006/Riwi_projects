package com.talentboard;

/**
 * Clase principal de Spring Boot que arranca la aplicación TalentBoard.
 * Contiene el método main que inicia el contexto de Spring.
 */

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
@SpringBootApplication
@EnableJpaAuditing
public class TalentBoardApplication {
    /**
     * Método que main.
     */
    public static void main(String[] args) {
        SpringApplication.run(TalentBoardApplication.class, args);
    }
}
