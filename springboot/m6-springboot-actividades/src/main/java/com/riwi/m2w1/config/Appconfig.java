package com.riwi.m2w1.config;

import com.riwi.m2w1.models.Event;
import com.riwi.m2w1.models.Venue;
import com.riwi.m2w1.repositories.EventRepository;
import com.riwi.m2w1.repositories.VenueRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Seeder de datos iniciales.
 *
 * Solo inserta datos si las tablas están vacías (idempotente).
 * Con H2 persistente, tras el primer arranque ya no vuelve a insertar.
 */
@Configuration
public class Appconfig {
    
}
