-- ============================================================
-- V1: Estructura inicial de tablas (Eventify)
-- ============================================================

CREATE TABLE venues (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(150) NOT NULL,
    address  VARCHAR(300) NOT NULL,
    city     VARCHAR(100) NOT NULL,
    capacity INT          NOT NULL CHECK (capacity >= 1)
);

CREATE TABLE events (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    date        VARCHAR(10)  NOT NULL,
    description VARCHAR(500) NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    venue_id    BIGINT       NOT NULL,
    CONSTRAINT fk_event_venue FOREIGN KEY (venue_id) REFERENCES venues(id)
);
