-- ============================================================
-- V2: Nueva entidad Category y relación Many-to-Many con Event
-- ============================================================

CREATE TABLE categories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(300)
);

-- Tabla intermedia con nombres explícitos (TASK 1)
CREATE TABLE events_categories (
    event_id    BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    PRIMARY KEY (event_id, category_id),
    CONSTRAINT fk_ec_event    FOREIGN KEY (event_id)    REFERENCES events(id),
    CONSTRAINT fk_ec_category FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- Seed de categorías base
INSERT INTO categories (name, description) VALUES
    ('Conciertos',    'Eventos musicales en vivo de todos los géneros'),
    ('Talleres',      'Actividades educativas y de aprendizaje práctico'),
    ('Conferencias',  'Charlas y exposiciones académicas o empresariales'),
    ('Deportes',      'Competencias y eventos deportivos de toda índole'),
    ('Gastronomía',   'Ferias, festivales y experiencias culinarias'),
    ('Festivales',    'Celebraciones culturales y festivales temáticos'),
    ('Teatro',        'Obras de teatro, danza y artes escénicas');
