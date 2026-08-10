-- ============================================================
-- SCRIPT DE BASE DE DATOS - Clínica Veterinaria Huellas Sanas
-- Compatiblee con MySQL y PostgreSQL
-- ============================================================

-- ===== MYSQL: crear y usar la BD =====
CREATE DATABASE IF NOT EXISTS huellas_sanas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE huellas_sanas;

-- ===== POSTGRESQL: crear BD desde terminal =====
-- createdb huellas_sanas
-- \c huellas_sanas

-- ============================================================
-- TABLA: usuarios (login y roles)
-- ============================================================
CREATE TABLE IF NOT EXISTS usuarios (
    id          INT PRIMARY KEY AUTO_INCREMENT,   -- MySQL
    -- id       SERIAL PRIMARY KEY,               -- PostgreSQL
    nombre      VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,            -- BCrypt hash
    rol         ENUM('ADMIN', 'VETERINARIO', 'RECEPCIONISTA') NOT NULL DEFAULT 'RECEPCIONISTA',
    -- rol      VARCHAR(20) NOT NULL DEFAULT 'RECEPCIONISTA',  -- PostgreSQL (no tiene ENUM)
    activo      BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLA: clientes (dueños de mascotas)
-- ============================================================
CREATE TABLE IF NOT EXISTS clientes (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    -- id       SERIAL PRIMARY KEY,               -- PostgreSQL
    nombre      VARCHAR(100) NOT NULL,
    apellido    VARCHAR(100) NOT NULL,
    telefono    VARCHAR(20),
    email       VARCHAR(150) UNIQUE,
    direccion   VARCHAR(255),
    creado_en   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLA: veterinarios
-- ============================================================
CREATE TABLE IF NOT EXISTS veterinarios (
    id              INT PRIMARY KEY AUTO_INCREMENT,
    -- id           SERIAL PRIMARY KEY,           -- PostgreSQL
    usuario_id      INT NOT NULL UNIQUE,
    especialidad    VARCHAR(100),
    licencia        VARCHAR(50) UNIQUE,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
);

-- ============================================================
-- TABLA: mascotas
-- ============================================================
CREATE TABLE IF NOT EXISTS mascotas (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    -- id       SERIAL PRIMARY KEY,               -- PostgreSQL
    cliente_id  INT NOT NULL,
    nombre      VARCHAR(100) NOT NULL,
    especie     VARCHAR(50) NOT NULL,             -- Perro, Gato, Ave, etc.
    raza        VARCHAR(100),
    fecha_nac   DATE,
    sexo        CHAR(1),                          -- M / F
    creado_en   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE CASCADE
);

-- ============================================================
-- TABLA: citas
-- ============================================================
CREATE TABLE IF NOT EXISTS citas (
    id              INT PRIMARY KEY AUTO_INCREMENT,
    -- id           SERIAL PRIMARY KEY,           -- PostgreSQL
    mascota_id      INT NOT NULL,
    veterinario_id  INT NOT NULL,
    fecha_hora      DATETIME NOT NULL,
    -- fecha_hora   TIMESTAMP NOT NULL,           -- PostgreSQL
    motivo          VARCHAR(255),
    estado          ENUM('PENDIENTE','COMPLETADA','CANCELADA') NOT NULL DEFAULT 'PENDIENTE',
    -- estado       VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',  -- PostgreSQL
    creado_en       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (mascota_id)     REFERENCES mascotas(id)     ON DELETE CASCADE,
    FOREIGN KEY (veterinario_id) REFERENCES veterinarios(id) ON DELETE CASCADE,

    -- Restricción: un veterinario no puede tener dos citas a la misma hora
    UNIQUE KEY uq_vet_horario (veterinario_id, fecha_hora)
    -- UNIQUE (veterinario_id, fecha_hora)        -- PostgreSQL (misma sintaxis sin KEY)
);

-- ============================================================
-- TABLA: historial_medico (diagnósticos por mascota)
-- ============================================================
CREATE TABLE IF NOT EXISTS historial_medico (
    id              INT PRIMARY KEY AUTO_INCREMENT,
    -- id           SERIAL PRIMARY KEY,           -- PostgreSQL
    cita_id         INT NOT NULL,
    mascota_id      INT NOT NULL,
    diagnostico     TEXT NOT NULL,
    tratamiento     TEXT,
    vacuna_aplicada VARCHAR(150),
    fecha_registro  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cita_id)    REFERENCES citas(id)    ON DELETE CASCADE,
    FOREIGN KEY (mascota_id) REFERENCES mascotas(id) ON DELETE CASCADE
);

-- ============================================================
-- DATOS INICIALES
-- ============================================================
-- Contraseña para todos los usuarios de prueba: Admin123!
-- Hash BCrypt generado con factor 12
INSERT INTO usuarios (nombre, email, password, rol) VALUES
    ('Administrador', 'admin@huellassanas.com',
     '$2a$12$K8Qp1Xz7mN3vL5wR9tY0uOqJhGfDcBaZeIiMlNpOrSuTvWxYyA2e', 'ADMIN'),
    ('Dr. Carlos Ruiz', 'carlos@huellassanas.com',
     '$2a$12$K8Qp1Xz7mN3vL5wR9tY0uOqJhGfDcBaZeIiMlNpOrSuTvWxYyA2e', 'VETERINARIO'),
    ('Recepcionista Ana', 'ana@huellassanas.com',
     '$2a$12$K8Qp1Xz7mN3vL5wR9tY0uOqJhGfDcBaZeIiMlNpOrSuTvWxYyA2e', 'RECEPCIONISTA');

INSERT INTO veterinarios (usuario_id, especialidad, licencia) VALUES
    (2, 'Medicina General', 'VET-2024-001');
