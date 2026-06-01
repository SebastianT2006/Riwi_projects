package com.riwi.m2w1.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * TASK 3/4 — Configuración Swagger actualizada.
 *
 * Refleja:
 * - Uso de Records (EventSummaryDTO) en listados masivos.
 * - Nuevos endpoints de filtro (ciudad, categoría, fechas, capacidad).
 * - Documentación del soft-delete y @SQLRestriction.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI eventifyOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Eventify API — M2W2")
                        .description("""
                                API REST para gestión de eventos y lugares.

                                **Novedades M2W2:**
                                - **Soft-delete:** DELETE marca `active=false`; `@SQLRestriction` \
                                  filtra automáticamente los registros inactivos en TODAS las queries.
                                - **Record EventSummaryDTO:** listados masivos retornan Slice<EventSummaryDTO>, \
                                  proyección plana (id, name, date, venueName, city). Sin entidades pesadas.
                                - **Slice<T>:** paginación sin COUNT total, mejora la latencia con 200+ registros.
                                - **@EntityGraph:** resuelve el problema N+1 en un único JOIN.
                                - **Filtros avanzados:** /by-city, /by-category, /by-date, /by-capacity, /filter.
                                - **Flyway:** esquema versionado con V1, V2 (categorías) y V3 (seed 200 registros).

                                Panel visual en /admin/events y /admin/venues.
                                """)
                        .version("2.0.0"));
    }

    @Bean
    public GroupedOpenApi apiGroup() {
        return GroupedOpenApi.builder()
                .group("api")
                .pathsToMatch("/api/**")
                .build();
    }
}
