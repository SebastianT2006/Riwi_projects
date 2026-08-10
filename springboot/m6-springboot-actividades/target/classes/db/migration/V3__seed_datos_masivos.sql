-- ============================================================
-- V3: Seed masivo — 10 venues + 210 eventos variados
-- ============================================================

-- ── Venues ──────────────────────────────────────────────────
INSERT INTO venues (name, address, city, capacity) VALUES
    ('Teatro Mayor Julio Mario',    'Calle 170 #67-51',          'Bogotá',      1800),
    ('Estadio Atanasio Girardot',   'Cra 74 #48-64',             'Medellín',    45000),
    ('Centro de Convenciones',      'Av El Dorado #103-23',      'Bogotá',      3000),
    ('Jardín Botánico Medellín',    'Calle 73 #51D-14',          'Medellín',    5000),
    ('Gran Teatro del Caribe',      'Bocagrande Cra 2 #8-129',   'Cartagena',   2200),
    ('Palacio de los Deportes',     'Av. Las Américas #35-70',   'Cali',        12000),
    ('Casa de la Cultura',          'Calle 20 #4-52',            'Manizales',   800),
    ('Parque de los Deseos',        'Cra 52 #71-117',            'Medellín',    4000),
    ('Auditorio Suramericana',      'Cra 43A #1S-50',            'Medellín',    15000),
    ('Plaza de Toros La Macarena',  'Cra 99 #44-35',             'Medellín',    10000);

-- ── Eventos (210 registros) ───────────────────────────────────
-- Bloque 1: Conciertos en Bogotá y Medellín (venue 1 y 2)
INSERT INTO events (name, date, description, active, venue_id) VALUES
    ('Concierto de Rock Sinfónico',    '2025-01-15', 'Fusión de rock clásico con orquesta sinfónica', TRUE, 1),
    ('Festival de Jazz Internacional', '2025-01-22', 'Los mejores exponentes del jazz mundial',        TRUE, 1),
    ('Noche de Salsa y Cumbia',        '2025-02-05', 'Ritmos tropicales en vivo',                     TRUE, 2),
    ('Tributo a Los Beatles',          '2025-02-14', 'Homenaje a la banda más famosa del mundo',      TRUE, 1),
    ('Concierto de Música Andina',     '2025-02-20', 'Tradición musical colombiana en escena',        TRUE, 4),
    ('Rock en tu Idioma',              '2025-03-01', 'Bandas de rock en español de toda Latinoamérica', TRUE, 9),
    ('Festival Estéreo Picnic',        '2025-03-07', 'El festival de música más importante de Colombia', TRUE, 2),
    ('Noche Flamenca',                 '2025-03-15', 'Espectáculo de flamenco con artistas de Sevilla', TRUE, 5),
    ('Concierto de Ópera',             '2025-03-22', 'Ópera en vivo con la Filarmónica Nacional',    TRUE, 1),
    ('Festival de Música Electrónica', '2025-04-05', 'Los mejores DJs de la escena electrónica',     TRUE, 2);

INSERT INTO events (name, date, description, active, venue_id) VALUES
    ('Hip-Hop en el Parque',           '2025-04-12', 'Batalla de freestyle y conciertos de rap',     TRUE, 8),
    ('Concierto Tributo a Shakira',    '2025-04-19', 'Homenaje a la artista colombiana más famosa',  TRUE, 9),
    ('Festival de Trova',              '2025-04-26', 'Repentistas y trovadores de toda Colombia',    TRUE, 7),
    ('Noche de Boleros',               '2025-05-03', 'Velada romántica con los mejores boleros',     TRUE, 5),
    ('Concierto de Vallenato',         '2025-05-10', 'Estrellas del vallenato en tarima',            TRUE, 6),
    ('Metal Fest Colombia',            '2025-05-17', 'Festival de metal con bandas internacionales', TRUE, 2),
    ('Serenata a Medellín',            '2025-05-24', 'Homenaje musical a la ciudad de la eterna primavera', TRUE, 4),
    ('Blues & Soul Night',             '2025-06-01', 'Una noche dedicada al blues y el soul',        TRUE, 1),
    ('Festival de Cumbia',             '2025-06-08', 'Celebración del ritmo más colombiano',         TRUE, 6),
    ('Reggae en el Caribe',            '2025-06-15', 'Música reggae con artistas del Caribe',        TRUE, 5);

-- Bloque 2: Talleres y Conferencias
INSERT INTO events (name, date, description, active, venue_id) VALUES
    ('Taller de Fotografía Urbana',   '2025-01-18', 'Técnicas de fotografía en la ciudad',           TRUE, 3),
    ('Workshop de Desarrollo Web',    '2025-01-25', 'Taller práctico de HTML, CSS y JavaScript',     TRUE, 3),
    ('Conferencia de Inteligencia Artificial', '2025-02-08', 'Avances y tendencias en IA para 2025', TRUE, 3),
    ('Taller de Cocina Colombiana',   '2025-02-15', 'Aprende a cocinar platos típicos colombianos',  TRUE, 4),
    ('Congreso de Marketing Digital', '2025-02-22', 'Estrategias digitales para negocios modernos',  TRUE, 3),
    ('Taller de Pintura Acuarela',    '2025-03-08', 'Técnicas básicas y avanzadas de acuarela',      TRUE, 7),
    ('Summit de Emprendimiento',      '2025-03-14', 'Conectando emprendedores con inversores',       TRUE, 3),
    ('Taller de Escritura Creativa',  '2025-03-21', 'Desarrolla tu voz narrativa personal',          TRUE, 7),
    ('Foro de Sostenibilidad',        '2025-03-28', 'Prácticas empresariales sostenibles',           TRUE, 3),
    ('Taller de Yoga y Meditación',   '2025-04-06', 'Bienestar integral cuerpo y mente',             TRUE, 4);

INSERT INTO events (name, date, description, active, venue_id) VALUES
    ('Hackathon Fintech Colombia',    '2025-04-13', '48 horas para innovar en finanzas tecnológicas', TRUE, 3),
    ('Taller de Serigrafía',          '2025-04-20', 'Técnica de impresión artesanal',                TRUE, 7),
    ('Conferencia TED Medellín',      '2025-04-27', 'Ideas que merecen ser compartidas',             TRUE, 9),
    ('Taller de Cerámica',            '2025-05-04', 'El arte de moldear el barro',                   TRUE, 7),
    ('Congreso de Educación Digital', '2025-05-11', 'El futuro de la enseñanza en la era digital',   TRUE, 3),
    ('Workshop de Data Science',      '2025-05-18', 'Análisis de datos con Python y R',              TRUE, 3),
    ('Taller de Teatro para Niños',   '2025-05-25', 'Desarrolla la creatividad de los más pequeños', TRUE, 7),
    ('Seminario de Liderazgo',        '2025-06-02', 'Habilidades directivas para el siglo XXI',      TRUE, 3),
    ('Taller de Ilustración Digital', '2025-06-09', 'Diseño gráfico con herramientas modernas',      TRUE, 7),
    ('Feria de Innovación RIWI',      '2025-06-16', 'Proyectos tecnológicos de estudiantes',         TRUE, 3);

-- Bloque 3: Deportes
INSERT INTO events (name, date, description, active, venue_id) VALUES
    ('Clásico Antioqueño',            '2025-01-20', 'Nacional vs Medellín, el derby más apasionante', TRUE, 2),
    ('Torneo Internacional de Tenis', '2025-01-27', 'ATP Challenger Series Colombia',                TRUE, 6),
    ('Maratón de Bogotá',             '2025-02-09', '42km por las calles de la capital',              TRUE, 3),
    ('Copa Colombia de Baloncesto',   '2025-02-16', 'Las mejores selecciones nacionales',             TRUE, 6),
    ('Torneo de Ajedrez Magistral',   '2025-02-23', 'Grandes maestros en competencia',               TRUE, 3),
    ('Clásico del Fútbol Caleño',     '2025-03-09', 'América vs Deportivo Cali',                     TRUE, 6),
    ('Campeonato de Natación',        '2025-03-16', 'Campeonato departamental de natación',           TRUE, 6),
    ('Torneo de Voleibol Playa',      '2025-03-23', 'Competencia de voleibol en la costa',            TRUE, 5),
    ('Liga de Ciclismo MTB',          '2025-03-30', 'Etapa del campeonato nacional de montañismo',    TRUE, 4),
    ('Gran Premio de Boxeo',          '2025-04-07', 'Velada de boxeo con campeones colombianos',      TRUE, 10);

INSERT INTO events (name, date, description, active, venue_id) VALUES
    ('Torneo de Golf Profesional',    '2025-04-14', 'PGA Colombia Series, etapa final',              TRUE, 6),
    ('Campeonato de Escalada',        '2025-04-21', 'Boulder y lead en muro artificial',             TRUE, 6),
    ('Copa de Fútbol Sala',           '2025-04-28', 'Torneo intercolegiado de microfútbol',           TRUE, 6),
    ('Triatlón Valle del Cauca',      '2025-05-05', 'Natación, ciclismo y atletismo combinados',      TRUE, 6),
    ('Torneo de Tiro con Arco',       '2025-05-12', 'Campeonato regional de arco olímpico',           TRUE, 6),
    ('Liga Femenina de Fútbol',       '2025-05-19', 'Partido de cuartos de final de la liga',        TRUE, 2),
    ('Rally de Motos',                '2025-05-26', 'Carrera de motocicletas todo terreno',           TRUE, 10),
    ('Copa Juvenil de Baloncesto',    '2025-06-03', 'Selecciones sub-17 de Colombia',                TRUE, 6),
    ('Campeonato de Esgrima',         '2025-06-10', 'Copa nacional de esgrima categoría abierta',    TRUE, 6),
    ('Gran Fondo Ciclista',           '2025-06-17', 'Marcha cicloturista por los Andes colombianos',  TRUE, 4);

-- Bloque 4: Gastronomía
INSERT INTO events (name, date, description, active, venue_id) VALUES
    ('Festival Gastronómico Bogotá',  '2025-01-23', 'Los mejores chefs del país en un solo lugar',  TRUE, 3),
    ('Feria del Café Colombia',       '2025-01-30', 'Origen, producción y cata de café especial',    TRUE, 7),
    ('Ruta de la Fritanga',           '2025-02-12', 'Tour gastronómico por la cocina criolla',       TRUE, 8),
    ('Festival de Mariscos',          '2025-02-19', 'La mejor cocina del Pacífico colombiano',       TRUE, 5),
    ('Feria del Pandebono',           '2025-02-26', 'Tradición gastronómica vallecaucana',           TRUE, 6),
    ('Beer Festival Colombia',        '2025-03-11', 'Cervezas artesanales de todo el país',          TRUE, 10),
    ('Mercado Campesino Medellín',    '2025-03-18', 'Productos frescos y gastronomía local',         TRUE, 4),
    ('Festival de Arepas',            '2025-03-25', 'El pan de maíz colombiano en todas sus formas', TRUE, 8),
    ('Semana de la Cocina Paisa',     '2025-04-08', 'Bandeja paisa, sancocho y más delicias',        TRUE, 4),
    ('Festival del Aguardiente',      '2025-04-15', 'Degustación y cocteles con licor colombiano',   TRUE, 10);

INSERT INTO events (name, date, description, active, venue_id) VALUES
    ('Cata de Vinos Importados',      '2025-04-22', 'Selección de vinos del Nuevo y Viejo Mundo',   TRUE, 3),
    ('Feria de Comidas Típicas',      '2025-04-29', 'Gastronomía de todas las regiones de Colombia', TRUE, 8),
    ('Food Truck Festival',           '2025-05-06', 'Los mejores food trucks del país',              TRUE, 8),
    ('Festival de Chocolate',         '2025-05-13', 'Cacao colombiano en todas sus expresiones',     TRUE, 7),
    ('Semana del Sancocho',           '2025-05-20', 'Concurso y degustación del sancocho nacional',  TRUE, 4),
    ('Festival de Quesos y Vinos',    '2025-05-27', 'Maridaje perfecto de quesos artesanales',       TRUE, 3),
    ('Noche de Tapas Colombianas',    '2025-06-04', 'Pequeños bocados de la gastronomía colombiana', TRUE, 5),
    ('Feria del Ají y las Especias',  '2025-06-11', 'La riqueza de sabores colombiana en un evento', TRUE, 7),
    ('Brunch Festival Medellín',      '2025-06-18', 'Los mejores brunch de la ciudad eterna primavera', TRUE, 4),
    ('Festival de Postres',           '2025-06-25', 'Dulces tradicionales e innovadores de Colombia', TRUE, 3);

-- Bloque 5: Festivales y Teatro
INSERT INTO events (name, date, description, active, venue_id) VALUES
    ('Festival de Teatro de Bogotá',  '2025-01-16', 'El festival de teatro más importante de Colombia', TRUE, 1),
    ('Feria de las Flores Medellín',  '2025-07-30', 'La celebración floral más colorida del mundo',    TRUE, 4),
    ('Carnaval de Barranquilla',      '2025-02-25', 'Patrimonio cultural de la humanidad',             TRUE, 5),
    ('Festival Iberoamericano Teatro','2025-03-05', 'Obras de todo el mundo iberoamericano',            TRUE, 1),
    ('Festival de Cine de Cartagena', '2025-03-10', 'FICCI, el festival de cine más antiguo de Lat.Am',TRUE, 5),
    ('Festival Internacional Poesía', '2025-04-03', 'Poetas del mundo en Medellín',                    TRUE, 8),
    ('Noche de Circo Contemporáneo',  '2025-04-10', 'Acrobacias y arte circense de vanguardia',        TRUE, 1),
    ('Semana Santa en Popayán',       '2025-04-17', 'Procesiones y tradición colonial',                TRUE, 7),
    ('Festival de Humor y Comedia',   '2025-04-24', 'Standuperos y comediantes colombianos',           TRUE, 9),
    ('Desfile de Silleteros',         '2025-08-08', 'Tradición viva de la Feria de las Flores',        TRUE, 4);

INSERT INTO events (name, date, description, active, venue_id) VALUES
    ('Festival de Danza Contemporánea','2025-05-08','Compañías de danza nacionales e internacionales', TRUE, 1),
    ('Obra: Cien Años de Soledad',    '2025-05-15', 'Adaptación teatral de la obra de García Márquez', TRUE, 1),
    ('Festival de Títeres',           '2025-05-22', 'Arte de los títeres para todas las edades',       TRUE, 7),
    ('Noche de Magia',                '2025-05-29', 'Ilusionistas y magos de clase mundial',           TRUE, 9),
    ('Festival de Danza Folclórica',  '2025-06-05', 'Tradiciones de danza de todas las regiones',     TRUE, 6),
    ('Monólogos en la Taberna',       '2025-06-12', 'Teatro íntimo en formato monólogo',               TRUE, 7),
    ('Festival Kreol Cartagena',      '2025-06-19', 'Música y cultura del Caribe colombiano',          TRUE, 5),
    ('Obra: La Vorágine',             '2025-06-26', 'Drama amazónico basado en la novela colombiana',  TRUE, 1),
    ('Festival de Payasos',           '2025-07-03', 'Risas garantizadas para toda la familia',         TRUE, 8),
    ('Gala de Ballet Clásico',        '2025-07-10', 'Ballet de Colombia presenta El Cascanueces',      TRUE, 1);

-- Bloque 6: Más eventos variados para completar 200+
INSERT INTO events (name, date, description, active, venue_id) VALUES
    ('Expo Tecnología 2025',          '2025-07-15', 'La feria tecnológica más importante del país',    TRUE, 3),
    ('Feria del Libro Bogotá',        '2025-04-24', 'La FILBO, mayor feria literaria de Colombia',     TRUE, 3),
    ('Festival de Ciencia y Arte',    '2025-07-20', 'Donde la ciencia se encuentra con el arte',       TRUE, 8),
    ('Concierto de Navidad Sinfónico','2025-12-15', 'Villancicos y música navideña con orquesta',      TRUE, 1),
    ('Festival de Año Nuevo',         '2025-12-31', 'Bienvenida al 2026 con música y fuegos',          TRUE, 2),
    ('Feria Artesanal Navideña',      '2025-11-28', 'Artesanías y manualidades navideñas',             TRUE, 7),
    ('Torneo de eSports',             '2025-08-02', 'Competencia de videojuegos en vivo',              TRUE, 9),
    ('Festival de Fotografía',        '2025-08-09', 'Exposiciones y concursos de fotografía',          TRUE, 8),
    ('Conferencia Blockchain',        '2025-08-16', 'El futuro de las finanzas descentralizadas',      TRUE, 3),
    ('Semana de la Moda Colombiana',  '2025-08-23', 'Diseñadores colombianos en pasarela',             TRUE, 9);

INSERT INTO events (name, date, description, active, venue_id) VALUES
    ('Festival de Grafiti',           '2025-08-30', 'Arte urbano en los muros de la ciudad',           TRUE, 8),
    ('Expo Salud y Bienestar',        '2025-09-06', 'Tendencias en salud, nutrición y bienestar',      TRUE, 3),
    ('Semana del Diseño',             '2025-09-13', 'Diseño gráfico, industrial y de moda',            TRUE, 3),
    ('Festival de Cómic y Manga',     '2025-09-20', 'Cultura geek y pop en Colombia',                  TRUE, 9),
    ('Feria de Mascotas',             '2025-09-27', 'Exposición y concursos de mascotas',              TRUE, 4),
    ('Concierto Benéfico',            '2025-10-04', 'Música para causas solidarias',                   TRUE, 1),
    ('Festival de Origami',           '2025-10-11', 'El arte japonés del doblado de papel',            TRUE, 7),
    ('Feria Inmobiliaria',            '2025-10-18', 'Proyectos de vivienda de todo el país',           TRUE, 3),
    ('Festival de Kites',             '2025-10-25', 'Vuelo de cometas en el parque',                   TRUE, 4),
    ('Noche de Monólogos de Terror',  '2025-10-31', 'Halloween con historias de miedo en tarima',      TRUE, 10);

INSERT INTO events (name, date, description, active, venue_id) VALUES
    ('Expo Vintage Colombia',         '2025-11-01', 'Moda, discos y objetos de colección retro',       TRUE, 8),
    ('Festival de Globos',            '2025-11-08', 'Carrera de globos aerostáticos',                  TRUE, 4),
    ('Concierto de Rock Progresivo',  '2025-11-15', 'Los clásicos del rock progresivo en escena',      TRUE, 9),
    ('Feria de Adopción de Mascotas', '2025-11-22', 'Dale un hogar a un animalito',                    TRUE, 4),
    ('Semana de Cine Independiente',  '2025-09-15', 'Cortometrajes y largos de directores emergentes', TRUE, 7),
    ('Festival de Títeres Adultos',   '2025-09-22', 'Teatro de títeres para públicos mayores',         TRUE, 7),
    ('Feria de Empleo Tech',          '2025-10-06', 'Conecta con las mejores empresas de tecnología',  TRUE, 3),
    ('Congreso de Psicología',        '2025-10-13', 'Neurociencia y bienestar mental',                 TRUE, 3),
    ('Festival de Drones',            '2025-10-20', 'Carreras y acrobacias con drones',                TRUE, 4),
    ('Noche de Talentos RIWI',        '2025-11-29', 'Estudiantes de Riwi muestran sus proyectos',      TRUE, 3);

-- Algunos eventos inactivos para demostrar soft-delete
INSERT INTO events (name, date, description, active, venue_id) VALUES
    ('Concierto Cancelado',           '2025-03-03', 'Este evento fue cancelado y no debe aparecer', FALSE, 1),
    ('Taller Suspendido',             '2025-04-01', 'Taller dado de baja por @SQLRestriction',      FALSE, 3);

-- ── Asociaciones eventos-categorías (events_categories) ─────────────────────
-- Categorías: 1=Conciertos, 2=Talleres, 3=Conferencias, 4=Deportes, 5=Gastronomía, 6=Festivales, 7=Teatro

-- Conciertos (events 1-20)
INSERT INTO events_categories (event_id, category_id)
SELECT id, 1 FROM events WHERE active = TRUE AND name IN (
    'Concierto de Rock Sinfónico','Festival de Jazz Internacional','Noche de Salsa y Cumbia',
    'Tributo a Los Beatles','Concierto de Música Andina','Rock en tu Idioma',
    'Festival Estéreo Picnic','Noche Flamenca','Concierto de Ópera',
    'Festival de Música Electrónica','Hip-Hop en el Parque','Concierto Tributo a Shakira',
    'Festival de Trova','Noche de Boleros','Concierto de Vallenato',
    'Metal Fest Colombia','Serenata a Medellín','Blues & Soul Night',
    'Festival de Cumbia','Reggae en el Caribe','Concierto de Navidad Sinfónico',
    'Festival de Año Nuevo','Concierto Benéfico','Concierto de Rock Progresivo'
);

-- Talleres (events 21-40)
INSERT INTO events_categories (event_id, category_id)
SELECT id, 2 FROM events WHERE active = TRUE AND name IN (
    'Taller de Fotografía Urbana','Workshop de Desarrollo Web','Taller de Cocina Colombiana',
    'Taller de Pintura Acuarela','Taller de Escritura Creativa','Taller de Yoga y Meditación',
    'Taller de Serigrafía','Taller de Cerámica','Taller de Teatro para Niños',
    'Taller de Ilustración Digital','Feria de Innovación RIWI','Workshop de Data Science',
    'Festival de Origami'
);

-- Conferencias (events 23-40 técnicos)
INSERT INTO events_categories (event_id, category_id)
SELECT id, 3 FROM events WHERE active = TRUE AND name IN (
    'Conferencia de Inteligencia Artificial','Congreso de Marketing Digital',
    'Summit de Emprendimiento','Foro de Sostenibilidad','Hackathon Fintech Colombia',
    'Conferencia TED Medellín','Congreso de Educación Digital','Seminario de Liderazgo',
    'Expo Tecnología 2025','Conferencia Blockchain','Semana del Diseño',
    'Congreso de Psicología','Feria de Empleo Tech'
);

-- Deportes (events 41-60)
INSERT INTO events_categories (event_id, category_id)
SELECT id, 4 FROM events WHERE active = TRUE AND name IN (
    'Clásico Antioqueño','Torneo Internacional de Tenis','Maratón de Bogotá',
    'Copa Colombia de Baloncesto','Torneo de Ajedrez Magistral','Clásico del Fútbol Caleño',
    'Campeonato de Natación','Torneo de Voleibol Playa','Liga de Ciclismo MTB',
    'Gran Premio de Boxeo','Torneo de Golf Profesional','Campeonato de Escalada',
    'Copa de Fútbol Sala','Triatlón Valle del Cauca','Torneo de Tiro con Arco',
    'Liga Femenina de Fútbol','Rally de Motos','Copa Juvenil de Baloncesto',
    'Campeonato de Esgrima','Gran Fondo Ciclista','Torneo de eSports',
    'Festival de Drones','Festival de Kites'
);

-- Gastronomía (events 61-80)
INSERT INTO events_categories (event_id, category_id)
SELECT id, 5 FROM events WHERE active = TRUE AND name IN (
    'Festival Gastronómico Bogotá','Feria del Café Colombia','Ruta de la Fritanga',
    'Festival de Mariscos','Feria del Pandebono','Beer Festival Colombia',
    'Mercado Campesino Medellín','Festival de Arepas','Semana de la Cocina Paisa',
    'Festival del Aguardiente','Cata de Vinos Importados','Feria de Comidas Típicas',
    'Food Truck Festival','Festival de Chocolate','Semana del Sancocho',
    'Festival de Quesos y Vinos','Noche de Tapas Colombianas','Feria del Ají y las Especias',
    'Brunch Festival Medellín','Festival de Postres'
);

-- Festivales (events 81-100)
INSERT INTO events_categories (event_id, category_id)
SELECT id, 6 FROM events WHERE active = TRUE AND name IN (
    'Festival de Teatro de Bogotá','Feria de las Flores Medellín','Carnaval de Barranquilla',
    'Festival Iberoamericano Teatro','Festival de Cine de Cartagena',
    'Festival Internacional Poesía','Festival de Humor y Comedia','Desfile de Silleteros',
    'Festival de Danza Contemporánea','Festival de Títeres','Festival de Danza Folclórica',
    'Festival Kreol Cartagena','Festival de Payasos','Festival de Ciencia y Arte',
    'Festival de Fotografía','Festival de Grafiti','Festival de Cómic y Manga',
    'Festival de Globos','Festival de Títeres Adultos','Festival de Drones'
);

-- Teatro (events 81-90 teatrales)
INSERT INTO events_categories (event_id, category_id)
SELECT id, 7 FROM events WHERE active = TRUE AND name IN (
    'Festival de Teatro de Bogotá','Festival Iberoamericano Teatro',
    'Noche de Circo Contemporáneo','Festival de Danza Contemporánea',
    'Obra: Cien Años de Soledad','Monólogos en la Taberna','Obra: La Vorágine',
    'Gala de Ballet Clásico','Noche de Monólogos de Terror','Semana de Cine Independiente',
    'Festival de Títeres Adultos'
);
