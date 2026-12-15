USE FifaDB;

-- ============================================================
-- Limpiar tablas
-- ============================================================
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE Asientos;
TRUNCATE TABLE LocalidadesPartido;
TRUNCATE TABLE PartidosFutbol;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- PartidosFutbol (104 registros)
-- ============================================================
INSERT INTO PartidosFutbol (Codigo, EquipoLocal, EquipoVisitante, FechaHora, EstadioCodigo) VALUES
('PAR-001', 'México', 'Sudáfrica', '2026-06-11 18:00:00', 'EST-012'),
('PAR-002', 'Corea del Sur', 'Chequia', '2026-06-11 21:00:00', 'EST-014'),
('PAR-003', 'Canadáá', 'Bosnia y Herzegovina', '2026-06-12 18:00:00', 'EST-016'),
('PAR-004', 'EE. UU.', 'Paraguay', '2026-06-12 20:00:00', 'EST-006'),
('PAR-005', 'Qatar', 'Suiza', '2026-06-13 14:00:00', 'EST-009'),
('PAR-006', 'Brasil', 'Marruecos', '2026-06-13 17:00:00', 'EST-001'),
('PAR-007', 'Haitíí', 'Escocia', '2026-06-13 20:00:00', 'EST-010'),
('PAR-008', 'Australia', 'Türkiye', '2026-06-13 23:00:00', 'EST-015'),
('PAR-009', 'Alemania', 'Curazao', '2026-06-14 12:00:00', 'EST-004'),
('PAR-010', 'Países Bajos', 'Japón', '2026-06-14 15:00:00', 'EST-002'),
('PAR-011', 'Costa de Marfil', 'Ecuador', '2026-06-14 18:00:00', 'EST-007'),
('PAR-012', 'Suecia', 'Túnez', '2026-06-14 21:00:00', 'EST-013'),
('PAR-013', 'España', 'Cabo Verde', '2026-06-15 11:00:00', 'EST-005'),
('PAR-014', 'Bélgica', 'Egipto', '2026-06-15 14:00:00', 'EST-008'),
('PAR-015', 'Arabia Saudita', 'Uruguay', '2026-06-15 17:00:00', 'EST-011'),
('PAR-016', 'Irán', 'Nueva Zelanda', '2026-06-15 20:00:00', 'EST-006'),
('PAR-017', 'Francia', 'Senegal', '2026-06-16 14:00:00', 'EST-001'),
('PAR-018', 'Irak', 'Noruega', '2026-06-16 17:00:00', 'EST-010'),
('PAR-019', 'Argentina', 'Argelia', '2026-06-16 20:00:00', 'EST-003'),
('PAR-020', 'Austria', 'Jordania', '2026-06-16 23:00:00', 'EST-009'),
('PAR-021', 'Portugal', 'RD Congo', '2026-06-17 12:00:00', 'EST-004'),
('PAR-022', 'Inglaterra', 'Croacia', '2026-06-17 15:00:00', 'EST-002'),
('PAR-023', 'Ghana', 'Panamáá', '2026-06-17 18:00:00', 'EST-016'),
('PAR-024', 'Uzbekistán', 'Colombia', '2026-06-17 21:00:00', 'EST-012'),
('PAR-025', 'Chequia', 'Sudáfrica', '2026-06-18 11:00:00', 'EST-005'),
('PAR-026', 'Suiza', 'Bosnia y Herzegovina', '2026-06-18 14:00:00', 'EST-006'),
('PAR-027', 'Canadáá', 'Qatar', '2026-06-18 17:00:00', 'EST-015'),
('PAR-028', 'México', 'Corea del Sur', '2026-06-18 20:00:00', 'EST-014'),
('PAR-029', 'EE. UU.', 'Australia', '2026-06-19 14:00:00', 'EST-008'),
('PAR-030', 'Escocia', 'Marruecos', '2026-06-19 17:00:00', 'EST-010'),
('PAR-031', 'Brasil', 'Haitíí', '2026-06-19 20:00:00', 'EST-007'),
('PAR-032', 'Türkiye', 'Paraguay', '2026-06-19 23:00:00', 'EST-009'),
('PAR-033', 'Países Bajos', 'Suecia', '2026-06-20 12:00:00', 'EST-004'),
('PAR-034', 'Alemania', 'Costa de Marfil', '2026-06-20 15:00:00', 'EST-016'),
('PAR-035', 'Ecuador', 'Curazao', '2026-06-20 19:00:00', 'EST-003'),
('PAR-036', 'Túnez', 'Japón', '2026-06-20 23:00:00', 'EST-013'),
('PAR-037', 'España', 'Arabia Saudita', '2026-06-21 11:00:00', 'EST-005'),
('PAR-038', 'Bélgica', 'Irán', '2026-06-21 14:00:00', 'EST-006'),
('PAR-039', 'Uruguay', 'Cabo Verde', '2026-06-21 17:00:00', 'EST-011'),
('PAR-040', 'Nueva Zelanda', 'Egipto', '2026-06-21 20:00:00', 'EST-015'),
('PAR-041', 'Argentina', 'Austria', '2026-06-22 12:00:00', 'EST-002'),
('PAR-042', 'Francia', 'Irak', '2026-06-22 17:00:00', 'EST-007'),
('PAR-043', 'Noruega', 'Senegal', '2026-06-22 19:00:00', 'EST-001'),
('PAR-044', 'Jordania', 'Argelia', '2026-06-22 22:00:00', 'EST-009'),
('PAR-045', 'Portugal', 'Uzbekistán', '2026-06-23 12:00:00', 'EST-004'),
('PAR-046', 'Inglaterra', 'Ghana', '2026-06-23 16:00:00', 'EST-010'),
('PAR-047', 'Panamáá', 'Croacia', '2026-06-23 18:00:00', 'EST-016'),
('PAR-048', 'Colombia', 'RD Congo', '2026-06-23 21:00:00', 'EST-014'),
('PAR-049', 'Canadáá', 'Suiza', '2026-06-24 14:00:00', 'EST-015'),
('PAR-050', 'Bosnia y Herz.', 'Qatar', '2026-06-24 14:00:00', 'EST-008'),
('PAR-051', 'Escocia', 'Brasil', '2026-06-24 17:00:00', 'EST-011'),
('PAR-052', 'Marruecos', 'Haitíí', '2026-06-24 17:00:00', 'EST-005'),
('PAR-053', 'México', 'Chequia', '2026-06-24 20:00:00', 'EST-012'),
('PAR-054', 'Sudáfrica', 'Corea del Sur', '2026-06-24 20:00:00', 'EST-013'),
('PAR-055', 'Ecuador', 'Alemania', '2026-06-25 15:00:00', 'EST-001'),
('PAR-056', 'Curazao', 'Costa de Marfil', '2026-06-25 15:00:00', 'EST-007'),
('PAR-057', 'Japón', 'Suecia', '2026-06-25 18:00:00', 'EST-002'),
('PAR-058', 'Túnez', 'Países Bajos', '2026-06-25 18:00:00', 'EST-003'),
('PAR-059', 'EE. UU.', 'Türkiye', '2026-06-25 21:00:00', 'EST-006'),
('PAR-060', 'Paraguay', 'Australia', '2026-06-25 21:00:00', 'EST-009'),
('PAR-061', 'Noruega', 'Francia', '2026-06-26 14:00:00', 'EST-010'),
('PAR-062', 'Senegal', 'Irak', '2026-06-26 14:00:00', 'EST-016'),
('PAR-063', 'Cabo Verde', 'Arabia Saudita', '2026-06-26 19:00:00', 'EST-004'),
('PAR-064', 'Uruguay', 'España', '2026-06-26 19:00:00', 'EST-014'),
('PAR-065', 'Egipto', 'Irán', '2026-06-26 22:00:00', 'EST-008'),
('PAR-066', 'Nueva Zelanda', 'Bélgica', '2026-06-26 22:00:00', 'EST-015'),
('PAR-067', 'Panamáá', 'Inglaterra', '2026-06-27 16:00:00', 'EST-001'),
('PAR-068', 'Croacia', 'Ghana', '2026-06-27 16:00:00', 'EST-007'),
('PAR-069', 'Colombia', 'Portugal', '2026-06-27 18:30:00', 'EST-011'),
('PAR-070', 'RD Congo', 'Uzbekistán', '2026-06-27 18:30:00', 'EST-005'),
('PAR-071', 'Argelia', 'Austria', '2026-06-27 21:00:00', 'EST-003'),
('PAR-072', 'Jordania', 'Argentina', '2026-06-27 21:00:00', 'EST-002'),
('PAR-073', 'Ganador R32 A', 'Ganador R32 B', '2026-06-28 20:00:00', 'EST-009'),
('PAR-074', 'Ganador R32 A', 'Ganador R32 B', '2026-06-30 20:00:00', 'EST-016'),
('PAR-075', 'Ganador R32 A', 'Ganador R32 B', '2026-06-30 20:00:00', 'EST-008'),
('PAR-076', 'Ganador R32 A', 'Ganador R32 B', '2026-06-30 20:00:00', 'EST-014'),
('PAR-077', 'Ganador R32 A', 'Ganador R32 B', '2026-06-28 20:00:00', 'EST-003'),
('PAR-078', 'Ganador R32 A', 'Ganador R32 B', '2026-06-29 20:00:00', 'EST-016'),
('PAR-079', 'Ganador R32 A', 'Ganador R32 B', '2026-06-30 20:00:00', 'EST-004'),
('PAR-080', 'Ganador R32 A', 'Ganador R32 B', '2026-06-30 20:00:00', 'EST-003'),
('PAR-081', 'Ganador R32 A', 'Ganador R32 B', '2026-06-30 20:00:00', 'EST-012'),
('PAR-082', 'Ganador R32 A', 'Ganador R32 B', '2026-06-29 20:00:00', 'EST-003'),
('PAR-083', 'Ganador R32 A', 'Ganador R32 B', '2026-06-29 20:00:00', 'EST-003'),
('PAR-084', 'Ganador R32 A', 'Ganador R32 B', '2026-06-29 20:00:00', 'EST-008'),
('PAR-085', 'Ganador R32 A', 'Ganador R32 B', '2026-06-28 20:00:00', 'EST-001'),
('PAR-086', 'Ganador R32 A', 'Ganador R32 B', '2026-06-29 20:00:00', 'EST-012'),
('PAR-087', 'Ganador R32 A', 'Ganador R32 B', '2026-06-30 20:00:00', 'EST-005'),
('PAR-088', 'Ganador R32 A', 'Ganador R32 B', '2026-06-30 20:00:00', 'EST-009'),
('PAR-089', 'Ganador R16 A', 'Ganador R16 B', '2026-07-06 20:00:00', 'EST-005'),
('PAR-090', 'Ganador R16 A', 'Ganador R16 B', '2026-07-05 20:00:00', 'EST-011'),
('PAR-091', 'Ganador R16 A', 'Ganador R16 B', '2026-07-06 20:00:00', 'EST-008'),
('PAR-092', 'Ganador R16 A', 'Ganador R16 B', '2026-07-05 20:00:00', 'EST-003'),
('PAR-093', 'Ganador R16 A', 'Ganador R16 B', '2026-07-06 20:00:00', 'EST-014'),
('PAR-094', 'Ganador R16 A', 'Ganador R16 B', '2026-07-05 20:00:00', 'EST-010'),
('PAR-095', 'Ganador R16 A', 'Ganador R16 B', '2026-07-07 20:00:00', 'EST-012'),
('PAR-096', 'Ganador R16 A', 'Ganador R16 B', '2026-07-04 20:00:00', 'EST-013'),
('PAR-097', 'Ganador QF A', 'Ganador QF B', '2026-07-09 20:00:00', 'EST-004'),
('PAR-098', 'Ganador QF A', 'Ganador QF B', '2026-07-09 20:00:00', 'EST-011'),
('PAR-099', 'Ganador QF A', 'Ganador QF B', '2026-07-10 20:00:00', 'EST-008'),
('PAR-100', 'Ganador QF A', 'Ganador QF B', '2026-07-10 20:00:00', 'EST-014'),
('PAR-101', 'Ganador SF A', 'Ganador SF B', '2026-07-15 20:00:00', 'EST-005'),
('PAR-102', 'Ganador SF A', 'Ganador SF B', '2026-07-15 20:00:00', 'EST-004'),
('PAR-103', 'Ganador 3RD A', 'Ganador 3RD B', '2026-07-18 20:00:00', 'EST-003'),
('PAR-104', 'Ganador FINAL A', 'Ganador FINAL B', '2026-07-19 20:00:00', 'EST-014');

-- ============================================================
-- LocalidadesPartido y Asientos (Generación Automática)
-- ============================================================
DECLARE done INT DEFAULT FALSE;
DECLARE partidoId VARCHAR(20);
DECLARE estId VARCHAR(20);
DECLARE capacidad INT;
DECLARE locId VARCHAR(50);
DECLARE fila INT;
DECLARE letraFila VARCHAR(1);

-- Temp table para capacidades de estadio (FifaDB no tiene tabla Estadios)
CREATE TEMPORARY TABLE IF NOT EXISTS TempEstadios (Codigo VARCHAR(20), Capacidad INT);
TRUNCATE TABLE TempEstadios;
INSERT INTO TempEstadios VALUES
('EST-001', 82500), ('EST-002', 80000), ('EST-003', 76416), ('EST-004', 72220),
('EST-005', 71000), ('EST-006', 70240), ('EST-007', 69796), ('EST-008', 69000),
('EST-009', 68500), ('EST-010', 65878), ('EST-011', 64767), ('EST-012', 83264),
('EST-013', 53500), ('EST-014', 49850), ('EST-015', 54500), ('EST-016', 45000);

DECLARE cursor_partidos CURSOR FOR
SELECT p.Codigo, p.EstadioCodigo, e.Capacidad
FROM PartidosFutbol p
JOIN TempEstadios e ON p.EstadioCodigo = e.Codigo;
DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;

OPEN cursor_partidos;
partido_loop: LOOP
    FETCH cursor_partidos INTO partidoId, estId, capacidad;
    IF done THEN LEAVE partido_loop; END IF;

    -- Crear LocalidadesPartido
    INSERT INTO LocalidadesPartido (Codigo, Descripcion, PartidoCodigo, Capacidad, PrecioBase) VALUES
    (CONCAT('L-', partidoId, '-1'), 'Palco VIP Norte', partidoId, FLOOR(capacidad * 0.05), 450.00),
    (CONCAT('L-', partidoId, '-2'), 'Palco VIP Sur', partidoId, FLOOR(capacidad * 0.05), 450.00),
    (CONCAT('L-', partidoId, '-3'), 'Tribuna Lateral', partidoId, FLOOR(capacidad * 0.30), 250.00),
    (CONCAT('L-', partidoId, '-4'), 'General Cabecera Norte', partidoId, FLOOR(capacidad * 0.30), 100.00),
    (CONCAT('L-', partidoId, '-5'), 'General Cabecera Sur', partidoId, FLOOR(capacidad * 0.30), 100.00);

    -- Generar Asientos
    -- 1. Palco VIP Norte (10)
    SET locId = CONCAT('L-', partidoId, '-1');
    INSERT INTO Asientos (CodigoAsiento, Fila, Numero, Estado, LocalidadPartidoCodigo)
    SELECT CONCAT('AS-', locId, '-A', n), 'A', n, 'LIBRE', locId
    FROM (SELECT 1 AS n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) t;

    -- 2. Palco VIP Sur (10)
    SET locId = CONCAT('L-', partidoId, '-2');
    INSERT INTO Asientos (CodigoAsiento, Fila, Numero, Estado, LocalidadPartidoCodigo)
    SELECT CONCAT('AS-', locId, '-A', n), 'A', n, 'LIBRE', locId
    FROM (SELECT 1 AS n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) t;

    -- 3. Tribuna Lateral (70)
    SET locId = CONCAT('L-', partidoId, '-3');
    SET fila = 1;
    WHILE fila <= 5 DO
        SET letraFila = CHAR(64 + fila);
        INSERT INTO Asientos (CodigoAsiento, Fila, Numero, Estado, LocalidadPartidoCodigo)
        SELECT CONCAT('AS-', locId, '-', letraFila, n), letraFila, n, 'LIBRE', locId
        FROM (SELECT 1 AS n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14) t;
        SET fila = fila + 1;
    END WHILE;

    -- 4. General Cabecera Norte (70)
    SET locId = CONCAT('L-', partidoId, '-4');
    SET fila = 1;
    WHILE fila <= 5 DO
        SET letraFila = CHAR(64 + fila);
        INSERT INTO Asientos (CodigoAsiento, Fila, Numero, Estado, LocalidadPartidoCodigo)
        SELECT CONCAT('AS-', locId, '-', letraFila, n), letraFila, n, 'LIBRE', locId
        FROM (SELECT 1 AS n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14) t;
        SET fila = fila + 1;
    END WHILE;

    -- 5. General Cabecera Sur (70)
    SET locId = CONCAT('L-', partidoId, '-5');
    SET fila = 1;
    WHILE fila <= 5 DO
        SET letraFila = CHAR(64 + fila);
        INSERT INTO Asientos (CodigoAsiento, Fila, Numero, Estado, LocalidadPartidoCodigo)
        SELECT CONCAT('AS-', locId, '-', letraFila, n), letraFila, n, 'LIBRE', locId
        FROM (SELECT 1 AS n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14) t;
        SET fila = fila + 1;
    END WHILE;

END LOOP;
CLOSE cursor_partidos;

DROP TEMPORARY TABLE IF EXISTS TempEstadios;

SELECT 'DML FifaDB (MySQL) ejecutado correctamente con ~230 asientos por partido.' AS mensaje;
