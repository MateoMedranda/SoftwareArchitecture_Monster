USE TicketPremiumDB;

-- ============================================================
-- Limpiar tablas
-- ============================================================
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE DetallesFactura;
TRUNCATE TABLE Facturas;
TRUNCATE TABLE Asientos;
TRUNCATE TABLE Localidades;
TRUNCATE TABLE Partidos;
TRUNCATE TABLE Estadios;
TRUNCATE TABLE Paises;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- Paises (3 registros)
-- ============================================================
INSERT INTO Paises (Codigo, Nombre, Continente) VALUES
('USA', 'Estados Unidos', 'América'),
('MEX', 'México', 'América'),
('CAN', 'Canadá', 'América');

-- ============================================================
-- Estadios (16 registros)
-- ============================================================
INSERT INTO Estadios (Codigo, Nombre, Ciudad, CapacidadTotal, PaisCodigo) VALUES
('EST-001', 'MetLife Stadium', 'New York/New Jersey', 82500, 'USA'),
('EST-002', 'AT&T Stadium', 'Dallas', 80000, 'USA'),
('EST-003', 'Arrowhead Stadium', 'Kansas City', 76416, 'USA'),
('EST-004', 'NRG Stadium', 'Houston', 72220, 'USA'),
('EST-005', 'Mercedes-Benz Stadium', 'Atlanta', 71000, 'USA'),
('EST-006', 'SoFi Stadium', 'Los Ángeles', 70240, 'USA'),
('EST-007', 'Lincoln Financial Field', 'Philadelphia', 69796, 'USA'),
('EST-008', 'Lumen Field', 'Seattle', 69000, 'USA'),
('EST-009', 'Levi\'s Stadium', 'San Francisco Bay Area', 68500, 'USA'),
('EST-010', 'Gillette Stadium', 'Boston', 65878, 'USA'),
('EST-011', 'Hard Rock Stadium', 'Miami', 64767, 'USA'),
('EST-012', 'Estadio Azteca', 'Ciudad de México', 83264, 'MEX'),
('EST-013', 'Estadio BBVA', 'Monterrey', 53500, 'MEX'),
('EST-014', 'Estadio Akron', 'Guadalajara', 49850, 'MEX'),
('EST-015', 'BC Place', 'Vancouver', 54500, 'CAN'),
('EST-016', 'BMO Field', 'Toronto', 45000, 'CAN');

-- ============================================================
-- Partidos (104 registros)
-- ============================================================
INSERT INTO Partidos (Codigo, EquipoLocal, EquipoVisitante, FechaHora, EstadioCodigo) VALUES
('PAR-001', 'México', 'Sudáfrica', '2026-06-11 18:00:00', 'EST-012'),
('PAR-002', 'Corea del Sur', 'Chequia', '2026-06-11 21:00:00', 'EST-014'),
('PAR-003', 'Canadáá', 'Bosnia y Herzegovina', '2026-06-12 18:00:00', 'EST-016'),
('PAR-004', 'EE. UU.', 'Paraguay', '2026-06-12 20:00:00', 'EST-006'),
('PAR-005', 'Qatar', 'Suiza', '2026-06-13 14:00:00', 'EST-009'),
('PAR-006', 'Brasil', 'Marruecos', '2026-06-13 17:00:00', 'EST-001'),
('PAR-007', 'Haitííí', 'Escocia', '2026-06-13 20:00:00', 'EST-010'),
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
('PAR-031', 'Brasil', 'Haitííí', '2026-06-19 20:00:00', 'EST-007'),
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
('PAR-052', 'Marruecos', 'Haitííí', '2026-06-24 17:00:00', 'EST-005'),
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
('PAR-073', 'Ganador R32 A', 'Ganador R32 B', '2026-06-28 20:00:00', 'EST-010'),
('PAR-074', 'Ganador R32 A', 'Ganador R32 B', '2026-06-29 20:00:00', 'EST-001'),
('PAR-075', 'Ganador R32 A', 'Ganador R32 B', '2026-06-29 20:00:00', 'EST-012'),
('PAR-076', 'Ganador R32 A', 'Ganador R32 B', '2026-06-28 20:00:00', 'EST-010'),
('PAR-077', 'Ganador R32 A', 'Ganador R32 B', '2026-06-28 20:00:00', 'EST-006'),
('PAR-078', 'Ganador R32 A', 'Ganador R32 B', '2026-06-28 20:00:00', 'EST-016'),
('PAR-079', 'Ganador R32 A', 'Ganador R32 B', '2026-06-28 20:00:00', 'EST-009'),
('PAR-080', 'Ganador R32 A', 'Ganador R32 B', '2026-06-29 20:00:00', 'EST-013'),
('PAR-081', 'Ganador R32 A', 'Ganador R32 B', '2026-06-28 20:00:00', 'EST-009'),
('PAR-082', 'Ganador R32 A', 'Ganador R32 B', '2026-06-30 20:00:00', 'EST-008'),
('PAR-083', 'Ganador R32 A', 'Ganador R32 B', '2026-06-28 20:00:00', 'EST-003'),
('PAR-084', 'Ganador R32 A', 'Ganador R32 B', '2026-06-29 20:00:00', 'EST-002'),
('PAR-085', 'Ganador R32 A', 'Ganador R32 B', '2026-06-29 20:00:00', 'EST-012'),
('PAR-086', 'Ganador R32 A', 'Ganador R32 B', '2026-06-30 20:00:00', 'EST-001'),
('PAR-087', 'Ganador R32 A', 'Ganador R32 B', '2026-06-28 20:00:00', 'EST-001'),
('PAR-088', 'Ganador R32 A', 'Ganador R32 B', '2026-06-28 20:00:00', 'EST-010'),
('PAR-089', 'Ganador R16 A', 'Ganador R16 B', '2026-07-07 20:00:00', 'EST-013'),
('PAR-090', 'Ganador R16 A', 'Ganador R16 B', '2026-07-06 20:00:00', 'EST-003'),
('PAR-091', 'Ganador R16 A', 'Ganador R16 B', '2026-07-06 20:00:00', 'EST-013'),
('PAR-092', 'Ganador R16 A', 'Ganador R16 B', '2026-07-05 20:00:00', 'EST-010'),
('PAR-093', 'Ganador R16 A', 'Ganador R16 B', '2026-07-04 20:00:00', 'EST-009'),
('PAR-094', 'Ganador R16 A', 'Ganador R16 B', '2026-07-06 20:00:00', 'EST-011'),
('PAR-095', 'Ganador R16 A', 'Ganador R16 B', '2026-07-07 20:00:00', 'EST-010'),
('PAR-096', 'Ganador R16 A', 'Ganador R16 B', '2026-07-06 20:00:00', 'EST-004'),
('PAR-097', 'Ganador QF A', 'Ganador QF B', '2026-07-10 20:00:00', 'EST-010'),
('PAR-098', 'Ganador QF A', 'Ganador QF B', '2026-07-09 20:00:00', 'EST-003'),
('PAR-099', 'Ganador QF A', 'Ganador QF B', '2026-07-09 20:00:00', 'EST-006'),
('PAR-100', 'Ganador QF A', 'Ganador QF B', '2026-07-11 20:00:00', 'EST-005'),
('PAR-101', 'Ganador SF A', 'Ganador SF B', '2026-07-14 20:00:00', 'EST-007'),
('PAR-102', 'Ganador SF A', 'Ganador SF B', '2026-07-14 20:00:00', 'EST-002'),
('PAR-103', 'Ganador 3RD A', 'Ganador 3RD B', '2026-07-18 20:00:00', 'EST-008'),
('PAR-104', 'Ganador FINAL A', 'Ganador FINAL B', '2026-07-19 20:00:00', 'EST-002');

-- ============================================================
-- Localidades y Asientos (Generación Automática)
-- ============================================================
DECLARE done INT DEFAULT FALSE;
DECLARE estId VARCHAR(20);
DECLARE capacidad INT;

DECLARE cursor_estadios CURSOR FOR SELECT Codigo, CapacidadTotal FROM Estadios;
DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;

OPEN cursor_estadios;
read_loop: LOOP
    FETCH cursor_estadios INTO estId, capacidad;
    IF done THEN LEAVE read_loop; END IF;

    INSERT INTO Localidades (Codigo, Descripcion, Capacidad, PrecioBase, EstadioCodigo) VALUES
    (CONCAT('L-', REPLACE(estId, 'EST-', ''), '-1'), 'Palco VIP Norte', FLOOR(capacidad * 0.05), 450.00, estId),
    (CONCAT('L-', REPLACE(estId, 'EST-', ''), '-2'), 'Palco VIP Sur', FLOOR(capacidad * 0.05), 450.00, estId),
    (CONCAT('L-', REPLACE(estId, 'EST-', ''), '-3'), 'Tribuna Lateral', FLOOR(capacidad * 0.30), 250.00, estId),
    (CONCAT('L-', REPLACE(estId, 'EST-', ''), '-4'), 'General Cabecera Norte', FLOOR(capacidad * 0.30), 100.00, estId),
    (CONCAT('L-', REPLACE(estId, 'EST-', ''), '-5'), 'General Cabecera Sur', FLOOR(capacidad * 0.30), 100.00, estId);
END LOOP;
CLOSE cursor_estadios;

-- Asientos por partido y localidad
DECLARE partidoId VARCHAR(20);
DECLARE estId2 VARCHAR(20);
DECLARE locFifaId VARCHAR(50);
DECLARE locTkId VARCHAR(50);
DECLARE fila INT;
DECLARE letraFila VARCHAR(1);

DECLARE cursor_partidos CURSOR FOR SELECT p.Codigo, p.EstadioCodigo FROM Partidos p;
DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;

OPEN cursor_partidos;
partido_loop: LOOP
    FETCH cursor_partidos INTO partidoId, estId2;
    IF done THEN LEAVE partido_loop; END IF;

    -- 1. Palco VIP Norte (10)
    SET locFifaId = CONCAT('L-', partidoId, '-1');
    SET locTkId = CONCAT('L-', REPLACE(estId2, 'EST-', ''), '-1');
    INSERT INTO Asientos (Codigo, Fila, Numero, Estado, LocalidadCodigo, PartidoCodigo)
    SELECT CONCAT('AS-', locFifaId, '-A', n), 'A', n, 'LIBRE', locTkId, partidoId
    FROM (SELECT 1 AS n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) t;

    -- 2. Palco VIP Sur (10)
    SET locFifaId = CONCAT('L-', partidoId, '-2');
    SET locTkId = CONCAT('L-', REPLACE(estId2, 'EST-', ''), '-2');
    INSERT INTO Asientos (Codigo, Fila, Numero, Estado, LocalidadCodigo, PartidoCodigo)
    SELECT CONCAT('AS-', locFifaId, '-A', n), 'A', n, 'LIBRE', locTkId, partidoId
    FROM (SELECT 1 AS n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) t;

    -- 3. Tribuna Lateral (70)
    SET locFifaId = CONCAT('L-', partidoId, '-3');
    SET locTkId = CONCAT('L-', REPLACE(estId2, 'EST-', ''), '-3');
    SET fila = 1;
    WHILE fila <= 5 DO
        SET letraFila = CHAR(64 + fila);
        INSERT INTO Asientos (Codigo, Fila, Numero, Estado, LocalidadCodigo, PartidoCodigo)
        SELECT CONCAT('AS-', locFifaId, '-', letraFila, n), letraFila, n, 'LIBRE', locTkId, partidoId
        FROM (SELECT 1 AS n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14) t;
        SET fila = fila + 1;
    END WHILE;

    -- 4. General Cabecera Norte (70)
    SET locFifaId = CONCAT('L-', partidoId, '-4');
    SET locTkId = CONCAT('L-', REPLACE(estId2, 'EST-', ''), '-4');
    SET fila = 1;
    WHILE fila <= 5 DO
        SET letraFila = CHAR(64 + fila);
        INSERT INTO Asientos (Codigo, Fila, Numero, Estado, LocalidadCodigo, PartidoCodigo)
        SELECT CONCAT('AS-', locFifaId, '-', letraFila, n), letraFila, n, 'LIBRE', locTkId, partidoId
        FROM (SELECT 1 AS n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14) t;
        SET fila = fila + 1;
    END WHILE;

    -- 5. General Cabecera Sur (70)
    SET locFifaId = CONCAT('L-', partidoId, '-5');
    SET locTkId = CONCAT('L-', REPLACE(estId2, 'EST-', ''), '-5');
    SET fila = 1;
    WHILE fila <= 5 DO
        SET letraFila = CHAR(64 + fila);
        INSERT INTO Asientos (Codigo, Fila, Numero, Estado, LocalidadCodigo, PartidoCodigo)
        SELECT CONCAT('AS-', locFifaId, '-', letraFila, n), letraFila, n, 'LIBRE', locTkId, partidoId
        FROM (SELECT 1 AS n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14) t;
        SET fila = fila + 1;
    END WHILE;

END LOOP;
CLOSE cursor_partidos;

-- ============================================================
-- Clientes
-- ============================================================
INSERT INTO Clientes (Cedula, Nombre, Apellido, FechaNacimiento, Genero, Telefono, Email, PasswordHash, Rol) VALUES
('1712345675', 'Monster', 'Admin', '1990-01-01', 'MASCULINO', '0999999999', 'monster@ticketpremium.com', '$2a$11$XJudBwF4RAtP0jW70kuh5OzheSBTu1M/kZ64v9fZsNa92bV4by.Sm', 'ADMIN'),
('1718765439', 'Maria', 'Garcia', '1985-10-20', 'FEMENINO', '0997654321', 'maria.garcia@email.com', '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE'),
('1709876542', 'Carlos', 'Lopez', '1995-03-08', 'MASCULINO', '0981239876', 'carlos.lopez@email.com', '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE'),
('1712345683', 'Ana', 'Clienta', '1998-07-22', 'FEMENINO', '0991111111', 'ana@email.com', '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE'),
('1712345691', 'Pedro', 'Usuario', '1992-03-15', 'MASCULINO', '0982222222', 'pedro@email.com', '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE');

SELECT 'DML TicketPremiumDB (MySQL) ejecutado correctamente.' AS mensaje;
