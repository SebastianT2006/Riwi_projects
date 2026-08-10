-- ═══════════════════════════════════════════════
--  HotelNova – Database Schema
-- ═══════════════════════════════════════════════

CREATE DATABASE IF NOT EXISTS hotelnova
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hotelnova;

-- ── Users (system users with roles) ──────────────
CREATE TABLE IF NOT EXISTS users (
    id           INT          AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(50)  NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,
    full_name    VARCHAR(100) NOT NULL,
    role         ENUM('ADMIN','RECEPTIONIST') NOT NULL DEFAULT 'RECEPTIONIST',
    active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ── Rooms ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS rooms (
    id           INT          AUTO_INCREMENT PRIMARY KEY,
    room_number  VARCHAR(10)  NOT NULL UNIQUE,
    type         ENUM('SINGLE','DOUBLE','SUITE') NOT NULL,
    price_per_night DECIMAL(10,2) NOT NULL,
    status       ENUM('AVAILABLE','OCCUPIED','MAINTENANCE') NOT NULL DEFAULT 'AVAILABLE',
    description  VARCHAR(255)
);

-- ── Guests ────────────────────────────────────────
CREATE TABLE IF NOT EXISTS guests (
    id           INT          AUTO_INCREMENT PRIMARY KEY,
    document_id  VARCHAR(20)  NOT NULL UNIQUE,
    first_name   VARCHAR(80)  NOT NULL,
    last_name    VARCHAR(80)  NOT NULL,
    email        VARCHAR(120) NOT NULL,
    phone        VARCHAR(20),
    active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ── Bookings ──────────────────────────────────────
CREATE TABLE IF NOT EXISTS bookings (
    id           INT          AUTO_INCREMENT PRIMARY KEY,
    room_id      INT          NOT NULL,
    guest_id     INT          NOT NULL,
    user_id      INT          NOT NULL,
    check_in     DATE         NOT NULL,
    check_out    DATE         NOT NULL,
    status       ENUM('ACTIVE','CHECKED_OUT','CANCELLED') NOT NULL DEFAULT 'ACTIVE',
    total_cost   DECIMAL(10,2),
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_booking_room  FOREIGN KEY (room_id)  REFERENCES rooms(id),
    CONSTRAINT fk_booking_guest FOREIGN KEY (guest_id) REFERENCES guests(id),
    CONSTRAINT fk_booking_user  FOREIGN KEY (user_id)  REFERENCES users(id)
);

-- ── Seed data ─────────────────────────────────────
INSERT INTO users (username, password, full_name, role) VALUES
    ('admin',       '$2a$10$pyEBPWX1OjfNXSiJQM5IfuGiFlnFBwCcgPvkqveMBftegJyVNilFW',  'Administrador HotelNova', 'ADMIN'),
    ('reception01',  '$2a$10$p9EGzhpkzTWYGwnKbX74q.mNE5wD4pxJ54chPxu0I6HA6p4xsoJKa',  'Recepcionista Uno', 'RECEPTIONIST');



INSERT INTO rooms (room_number, type, price_per_night, description) VALUES
    ('101', 'SINGLE', 80000,  'Habitación sencilla, vista al jardín'),
    ('102', 'SINGLE', 80000,  'Habitación sencilla, vista a la calle'),
    ('201', 'DOUBLE', 130000, 'Habitación doble, cama queen'),
    ('202', 'DOUBLE', 130000, 'Habitación doble, dos camas'),
    ('301', 'SUITE',  250000, 'Suite presidencial, jacuzzi');



-- ═══════════════════════════════════════════════
--  HotelNova – Database Schema (PostgreSQL)
-- ═══════════════════════════════════════════════

-- Conectate a la base de datos antes de ejecutar lo demás:
-- \c hotelnova;

-- ── USERS ────────────────────────────────────────
CREATE TABLE users (
    id           SERIAL PRIMARY KEY,
    username     VARCHAR(50) UNIQUE NOT NULL,
    password     VARCHAR(255) NOT NULL,
    full_name    VARCHAR(100) NOT NULL,
    role         VARCHAR(20) NOT NULL DEFAULT 'RECEPTIONIST'
        CHECK (role IN ('ADMIN','RECEPTIONIST')),
    active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ── ROOMS ────────────────────────────────────────
CREATE TABLE rooms (
    id              SERIAL PRIMARY KEY,
    room_number     VARCHAR(10) UNIQUE NOT NULL,
    type            VARCHAR(10) NOT NULL
        CHECK (type IN ('SINGLE','DOUBLE','SUITE')),
    price_per_night NUMERIC(10,2) NOT NULL,
    status          VARCHAR(15) NOT NULL DEFAULT 'AVAILABLE'
        CHECK (status IN ('AVAILABLE','OCCUPIED','MAINTENANCE')),
    description     VARCHAR(255)
);

-- ── GUESTS ───────────────────────────────────────
CREATE TABLE guests (
    id           SERIAL PRIMARY KEY,
    document_id  VARCHAR(20) UNIQUE NOT NULL,
    first_name   VARCHAR(80) NOT NULL,
    last_name    VARCHAR(80) NOT NULL,
    email        VARCHAR(120) NOT NULL,
    phone        VARCHAR(20),
    active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ── BOOKINGS ─────────────────────────────────────
CREATE TABLE bookings (
    id           SERIAL PRIMARY KEY,
    room_id      INT NOT NULL,
    guest_id     INT NOT NULL,
    user_id      INT NOT NULL,
    check_in     DATE NOT NULL,
    check_out    DATE NOT NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE','CHECKED_OUT','CANCELLED')),
    total_cost   NUMERIC(10,2),
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_booking_room
        FOREIGN KEY (room_id) REFERENCES rooms(id),

    CONSTRAINT fk_booking_guest
        FOREIGN KEY (guest_id) REFERENCES guests(id),

    CONSTRAINT fk_booking_user
        FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ── SEED DATA ────────────────────────────────────

INSERT INTO users (username, password, full_name, role) VALUES
    ('admin', '$2a$10$pyEBPWX1OjfNXSiJQM5IfuGiFlnFBwCcgPvkqveMBftegJyVNilFW', 'Administrador HotelNova', 'ADMIN'),
    ('reception01', '$2a$10$p9EGzhpkzTWYGwnKbX74q.mNE5wD4pxJ54chPxu0I6HA6p4xsoJKa', 'Recepcionista Uno', 'RECEPTIONIST');

INSERT INTO rooms (room_number, type, price_per_night, description) VALUES
    ('101', 'SINGLE', 80000, 'Habitación sencilla, vista al jardín'),
    ('102', 'SINGLE', 80000, 'Habitación sencilla, vista a la calle'),
    ('201', 'DOUBLE', 130000, 'Habitación doble, cama queen'),
    ('202', 'DOUBLE', 130000, 'Habitación doble, dos camas'),
    ('301', 'SUITE', 250000, 'Suite presidencial, jacuzzi');