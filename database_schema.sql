-- =====================================================================
-- PadelAnalytics - Script de Base de Datos MySQL (TP2 / TP3)
-- Universidad Siglo XXI - Seminario de Práctica
-- Alumno: Maximiliano Germán Pereyra (Legajo: INF017090)
-- =====================================================================

-- 1. CREACIÓN DE LA BASE DE DATOS
CREATE DATABASE IF NOT EXISTS padel_analytics DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE padel_analytics;

-- 2. SENTENCIAS DDL (CREACIÓN DE TABLAS)

-- Tabla: Entrenador
CREATE TABLE IF NOT EXISTS entrenador (
    id_entrenador INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE,
    academia VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- Tabla: Jugador
CREATE TABLE IF NOT EXISTS jugador (
    id_jugador INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE,
    posicion_cancha ENUM('DRIVE', 'REVES') NOT NULL
) ENGINE=InnoDB;

-- Tabla: Pareja
CREATE TABLE IF NOT EXISTS pareja (
    id_pareja INT AUTO_INCREMENT PRIMARY KEY,
    nombre_identificador VARCHAR(100) NOT NULL,
    id_jugador_drive INT NOT NULL,
    id_jugador_reves INT NOT NULL,
    FOREIGN KEY (id_jugador_drive) REFERENCES jugador(id_jugador) ON DELETE RESTRICT,
    FOREIGN KEY (id_jugador_reves) REFERENCES jugador(id_jugador) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Tabla: Partido
CREATE TABLE IF NOT EXISTS partido (
    id_partido INT AUTO_INCREMENT PRIMARY KEY,
    fecha_hora DATETIME DEFAULT CURRENT_TIMESTAMP,
    ubicacion VARCHAR(150) NOT NULL,
    id_entrenador INT NOT NULL,
    id_pareja_local INT NOT NULL,
    id_pareja_rival INT NOT NULL,
    punto_de_oro BOOLEAN DEFAULT FALSE,
    finalizado BOOLEAN DEFAULT FALSE,
    sets_local INT DEFAULT 0,
    sets_rival INT DEFAULT 0,
    FOREIGN KEY (id_entrenador) REFERENCES entrenador(id_entrenador) ON DELETE RESTRICT,
    FOREIGN KEY (id_pareja_local) REFERENCES pareja(id_pareja) ON DELETE RESTRICT,
    FOREIGN KEY (id_pareja_rival) REFERENCES pareja(id_pareja) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Tabla: Set
CREATE TABLE IF NOT EXISTS set_partido (
    id_set INT AUTO_INCREMENT PRIMARY KEY,
    id_partido INT NOT NULL,
    numero_set INT NOT NULL, -- 1, 2 o 3
    games_local INT DEFAULT 0,
    games_rival INT DEFAULT 0,
    en_tiebreak BOOLEAN DEFAULT FALSE,
    tb_local INT DEFAULT 0,
    tb_rival INT DEFAULT 0,
    FOREIGN KEY (id_partido) REFERENCES partido(id_partido) ON DELETE CASCADE,
    UNIQUE KEY uq_partido_set (id_partido, numero_set)
) ENGINE=InnoDB;

-- Tabla: Evento de Punto
CREATE TABLE IF NOT EXISTS evento_punto (
    id_evento INT AUTO_INCREMENT PRIMARY KEY,
    id_set INT NOT NULL,
    id_jugador INT NOT NULL, -- Jugador que produce el evento
    tipo_evento ENUM('WINNER', 'ERROR_FORZADO', 'ERROR_NO_FORZADO') NOT NULL,
    tipo_golpe ENUM('SMASH', 'VOLEA', 'BANDEJA', 'GLOBO', 'SALIDA_PARED', 'DEVOLUCION', 'SAQUE') DEFAULT NULL,
    cantidad_toques INT NOT NULL DEFAULT 0,
    marca_tiempo TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ganador_local BOOLEAN NOT NULL, -- TRUE si el punto lo ganó la pareja local, FALSE si el rival
    FOREIGN KEY (id_set) REFERENCES set_partido(id_set) ON DELETE CASCADE,
    FOREIGN KEY (id_jugador) REFERENCES jugador(id_jugador) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =====================================================================
-- 3. SENTENCIAS DML (INSERCIÓN, CONSULTA Y BORRADO DE REGISTROS)
-- =====================================================================

-- 3.1. Inserción de Datos Iniciales (Ejemplo de Setup)
INSERT INTO entrenador (nombre, correo, academia) 
VALUES ('Maximiliano Pereyra', 'maxi@padelstats.com', 'PadelStats Pro');

INSERT INTO jugador (nombre, correo, posicion_cancha) VALUES 
('Juan Perez', 'juan@padel.com', 'DRIVE'),
('Carlos Gomez', 'carlos@padel.com', 'REVES'),
('Esteban Quito', 'esteban@padel.com', 'DRIVE'),
('Lucas Diaz', 'lucas@padel.com', 'REVES');

-- Crear Parejas
INSERT INTO pareja (nombre_identificador, id_jugador_drive, id_jugador_reves) VALUES 
('Pareja Local (Juan/Carlos)', 1, 2),
('Pareja Rival (Esteban/Lucas)', 3, 4);

-- Iniciar Partido
INSERT INTO partido (ubicacion, id_entrenador, id_pareja_local, id_pareja_rival, punto_de_oro) 
VALUES ('Club La Cancha N1', 1, 1, 2, TRUE);

-- Crear primer Set
INSERT INTO set_partido (id_partido, numero_set) VALUES (1, 1);

-- 3.2. Registrar Puntos (Ejemplos)
-- Juan Perez (id: 1) mete un Winner de Smash tras 6 toques en el primer set
INSERT INTO evento_punto (id_set, id_jugador, tipo_evento, tipo_golpe, cantidad_toques, ganador_local) 
VALUES (1, 1, 'WINNER', 'SMASH', 6, TRUE);

-- Esteban Quito (id: 3) comete un Error No Forzado tras 3 toques en el primer set
INSERT INTO evento_punto (id_set, id_jugador, tipo_evento, tipo_golpe, cantidad_toques, ganador_local) 
VALUES (1, 3, 'ERROR_NO_FORZADO', 'DEVOLUCION', 3, TRUE);


-- 3.3. Consultas SQL de Negocio (Estadísticas y Trazabilidad)

-- A. Obtener el marcador actual del partido y sets finalizados
SELECT 
    p.id_partido,
    p.ubicacion,
    p.finalizado,
    p.sets_local,
    p.sets_rival,
    s.numero_set,
    s.games_local,
    s.games_rival
FROM partido p
LEFT JOIN set_partido s ON p.id_partido = s.id_partido
WHERE p.id_partido = 1;

-- B. Obtener cantidad de Winners por jugador en un partido específico
SELECT 
    j.nombre,
    COUNT(ep.id_evento) AS total_winners,
    AVG(ep.cantidad_toques) AS promedio_toques_rally
FROM evento_punto ep
JOIN jugador j ON ep.id_jugador = j.id_jugador
JOIN set_partido s ON ep.id_set = s.id_set
WHERE s.id_partido = 1 AND ep.tipo_evento = 'WINNER'
GROUP BY j.id_jugador, j.nombre;

-- C. Obtener cantidad de Errores por tipo para un jugador en un partido específico
SELECT 
    j.nombre,
    ep.tipo_evento,
    COUNT(ep.id_evento) AS total_errores
FROM evento_punto ep
JOIN jugador j ON ep.id_jugador = j.id_jugador
JOIN set_partido s ON ep.id_set = s.id_set
WHERE s.id_partido = 1 AND ep.tipo_evento IN ('ERROR_FORZADO', 'ERROR_NO_FORZADO')
GROUP BY j.id_jugador, j.nombre, ep.tipo_evento;


-- 3.4. Borrado de Registros (Lógica de Deshacer Punto - RF05)
-- Elimina el último punto registrado en un set determinado
DELETE FROM evento_punto 
WHERE id_set = 1 
ORDER BY id_evento DESC 
LIMIT 1;
