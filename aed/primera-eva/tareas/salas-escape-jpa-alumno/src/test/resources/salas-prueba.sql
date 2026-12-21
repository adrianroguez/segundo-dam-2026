BEGIN;

DROP TABLE IF EXISTS salas;

CREATE TABLE salas (
    id INTEGER PRIMARY KEY,
    nombre TEXT NOT NULL CHECK (length(trim(nombre)) BETWEEN 1 AND 120),
    tematica TEXT NOT NULL CHECK (length(trim(tematica)) BETWEEN 1 AND 60),
    precio_centimos INTEGER NOT NULL CHECK (precio_centimos BETWEEN 0 AND 1000000),
    min_jugadores INTEGER NOT NULL CHECK (min_jugadores BETWEEN 1 AND 20),
    max_jugadores INTEGER NOT NULL CHECK (max_jugadores BETWEEN min_jugadores AND 20),
    duracion_minutos INTEGER NOT NULL CHECK (duracion_minutos BETWEEN 1 AND 600)
) STRICT;

INSERT INTO salas (
    id, nombre, tematica, precio_centimos, min_jugadores, max_jugadores, duracion_minutos
) VALUES
    (1, 'El Templo perdido', 'Arqueología', 3100, 2, 8, 75),
    (2, 'Templo de los mayas', 'Arqueología', 2500, 3, 8, 60),
    (3, 'Expedición ártica', 'Ciencia ficción', 2900, 1, 4, 45),
    (4, 'Rescate orbital', 'Ciencia ficción', 4200, 2, 6, 90),
    (5, 'Misterio del Templo', 'Arqueología', 1800, 2, 5, 45),
    (6, 'El reloj maldito', 'Terror', 2700, 2, 6, 25),
    (7, 'El código del espía', 'Espionaje', 2300, 3, 5, 45),
    (8, 'Templo bajo tierra', 'Arqueología', 2500, 2, 8, 60),
    (9, 'La mansión encantada', 'Terror', 2700, 2, 5, 35),
    (10, 'La pirámide secreta', 'Arqueología', 3200, 2, 6, 60);

COMMIT;
