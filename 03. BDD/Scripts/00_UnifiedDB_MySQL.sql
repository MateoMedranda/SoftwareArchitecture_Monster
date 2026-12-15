-- ============================================================
-- TicketPremium FIFA 2026 - Esquema unificado MySQL
-- Base de datos unica usada por FedFutbol y TicketPrem.
-- Ejecutar sobre la base seleccionada (defaultdb en Aiven).
-- Script idempotente: CREATE TABLE IF NOT EXISTS + INSERT IGNORE.
-- ============================================================
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 1. Catalogo TicketPrem: Paises
-- ============================================================
CREATE TABLE IF NOT EXISTS Paises (
    Codigo        VARCHAR(10)    NOT NULL,
    Nombre        VARCHAR(100)   NOT NULL,
    Continente    VARCHAR(50)    NULL,
    CONSTRAINT PK_Paises PRIMARY KEY (Codigo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 2. Catalogo TicketPrem: Estadios
-- ============================================================
CREATE TABLE IF NOT EXISTS Estadios (
    Codigo         VARCHAR(10)    NOT NULL,
    Nombre         VARCHAR(100)   NOT NULL,
    Ciudad         VARCHAR(100)   NULL,
    Direccion      VARCHAR(200)  NULL,
    CapacidadTotal INT            NOT NULL,
    PaisCodigo     VARCHAR(10)    NOT NULL,
    Latitud        DECIMAL(10,7)  NULL,
    Longitud       DECIMAL(10,7)  NULL,
    CONSTRAINT PK_Estadios PRIMARY KEY (Codigo),
    CONSTRAINT FK_Estadios_Paises FOREIGN KEY (PaisCodigo)
        REFERENCES Paises (Codigo) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 3. Catalogo TicketPrem: Localidades (por estadio)
-- ============================================================
CREATE TABLE IF NOT EXISTS Localidades (
    Codigo         VARCHAR(30)    NOT NULL,
    Descripcion    VARCHAR(100)   NULL,
    Capacidad      INT            NOT NULL,
    PrecioBase     DECIMAL(18,2)  NOT NULL,
    EstadioCodigo  VARCHAR(10)    NOT NULL,
    CONSTRAINT PK_Localidades PRIMARY KEY (Codigo),
    CONSTRAINT FK_Localidades_Estadios FOREIGN KEY (EstadioCodigo)
        REFERENCES Estadios (Codigo) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 4. Catalogo TicketPrem: Partidos
-- ============================================================
CREATE TABLE IF NOT EXISTS Partidos (
    Codigo         VARCHAR(30)    NOT NULL,
    EquipoLocal    VARCHAR(100)   NOT NULL,
    EquipoVisitante VARCHAR(100)  NOT NULL,
    FechaHora      DATETIME(6)    NOT NULL,
    EstadioCodigo  VARCHAR(10)    NOT NULL,
    CONSTRAINT PK_Partidos PRIMARY KEY (Codigo),
    CONSTRAINT FK_Partidos_Estadios FOREIGN KEY (EstadioCodigo)
        REFERENCES Estadios (Codigo) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 5. Catalogo TicketPrem: Clientes
-- ============================================================
CREATE TABLE IF NOT EXISTS Clientes (
    Cedula          VARCHAR(20)    NOT NULL,
    Nombre          VARCHAR(100)   NOT NULL,
    Apellido        VARCHAR(100)   NOT NULL,
    FechaNacimiento DATETIME(6)    NOT NULL,
    Genero          VARCHAR(20)    NULL,
    Telefono        VARCHAR(20)    NULL,
    Email           VARCHAR(200)   NULL,
    PasswordHash    VARCHAR(256)   NOT NULL DEFAULT '',
    Rol             VARCHAR(20)    NOT NULL DEFAULT 'CLIENTE',
    CONSTRAINT PK_Clientes PRIMARY KEY (Cedula)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 6. TicketPrem: Asientos por partido / localidad
-- ============================================================
CREATE TABLE IF NOT EXISTS Asientos (
    Codigo           VARCHAR(80)    NOT NULL,
    Fila             VARCHAR(5)     NULL,
    Numero           INT            NOT NULL,
    Estado           VARCHAR(20)    NULL DEFAULT 'LIBRE',
    TimestampReserva DATETIME(6)    NULL,
    LocalidadCodigo  VARCHAR(30)    NOT NULL,
    PartidoCodigo    VARCHAR(30)    NOT NULL,
    CONSTRAINT PK_Asientos PRIMARY KEY (Codigo),
    CONSTRAINT FK_Asientos_Localidades FOREIGN KEY (LocalidadCodigo)
        REFERENCES Localidades (Codigo) ON DELETE CASCADE,
    CONSTRAINT FK_Asientos_Partidos FOREIGN KEY (PartidoCodigo)
        REFERENCES Partidos (Codigo) ON DELETE NO ACTION,
    INDEX IX_Asientos_Partido (PartidoCodigo),
    INDEX IX_Asientos_Localidad (LocalidadCodigo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 7. TicketPrem: Facturas
-- ============================================================
CREATE TABLE IF NOT EXISTS Facturas (
    Numero        VARCHAR(40)    NOT NULL,
    Fecha         DATETIME(6)    NOT NULL,
    Subtotal      DECIMAL(18,2)  NOT NULL,
    Descuento     DECIMAL(18,2)  NOT NULL,
    Iva           DECIMAL(18,2)  NOT NULL,
    Total         DECIMAL(18,2)  NOT NULL,
    MetodoPago    VARCHAR(30)    NULL,
    ClienteCedula VARCHAR(20)    NOT NULL,
    CONSTRAINT PK_Facturas PRIMARY KEY (Numero),
    CONSTRAINT FK_Facturas_Clientes FOREIGN KEY (ClienteCedula)
        REFERENCES Clientes (Cedula) ON DELETE CASCADE,
    INDEX IX_Facturas_Cliente (ClienteCedula)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS PagosQR (
    Id               CHAR(36)       NOT NULL,
    FacturaNumero    VARCHAR(40)    NOT NULL,
    Importe          DECIMAL(18,2)  NOT NULL,
    Moneda           CHAR(3)        NOT NULL DEFAULT 'USD',
    Estado           VARCHAR(20)    NOT NULL DEFAULT 'PENDIENTE',
    Payload          TEXT           NOT NULL,
    FechaCreacion    DATETIME(6)    NOT NULL,
    FechaExpiracion  DATETIME(6)    NOT NULL,
    FechaConfirmacion DATETIME(6)   NULL,
    CONSTRAINT PK_PagosQR PRIMARY KEY (Id),
    CONSTRAINT FK_PagosQR_Facturas FOREIGN KEY (FacturaNumero)
        REFERENCES Facturas (Numero) ON DELETE CASCADE,
    INDEX IX_PagosQR_Factura (FacturaNumero),
    INDEX IX_PagosQR_EstadoExpira (Estado, FechaExpiracion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 8. TicketPrem: DetallesFactura
-- ============================================================
CREATE TABLE IF NOT EXISTS DetallesFactura (
    Id             INT            NOT NULL AUTO_INCREMENT,
    FacturaNumero  VARCHAR(40)    NOT NULL,
    AsientoCodigo  VARCHAR(80)    NOT NULL,
    PrecioUnitario DECIMAL(18,2)  NOT NULL,
    CONSTRAINT PK_DetallesFactura PRIMARY KEY (Id),
    CONSTRAINT FK_DetallesFactura_Facturas FOREIGN KEY (FacturaNumero)
        REFERENCES Facturas (Numero) ON DELETE CASCADE,
    CONSTRAINT FK_DetallesFactura_Asientos FOREIGN KEY (AsientoCodigo)
        REFERENCES Asientos (Codigo) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 9. FedFutbol: PartidosFutbol
-- ============================================================
CREATE TABLE IF NOT EXISTS PartidosFutbol (
    Codigo          VARCHAR(50)   NOT NULL,
    EquipoLocal     VARCHAR(100)  NOT NULL,
    EquipoVisitante VARCHAR(100)  NOT NULL,
    FechaHora       DATETIME(6)   NOT NULL,
    EstadioCodigo   VARCHAR(50)   NOT NULL,
    CONSTRAINT PK_PartidosFutbol PRIMARY KEY (Codigo),
    INDEX IX_PartidosFutbol_Fecha (FechaHora)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 10. FedFutbol: LocalidadesPartido
-- ============================================================
CREATE TABLE IF NOT EXISTS LocalidadesPartido (
    Codigo         VARCHAR(80)   NOT NULL,
    Descripcion    VARCHAR(100)  NOT NULL,
    PartidoCodigo  VARCHAR(50)   NOT NULL,
    Capacidad      INT           NOT NULL,
    Disponibilidad INT           NOT NULL,
    PrecioBase     DECIMAL(18,2) NOT NULL,
    CONSTRAINT PK_LocalidadesPartido PRIMARY KEY (Codigo),
    CONSTRAINT FK_LocalidadesPartido_PartidosFutbol FOREIGN KEY (PartidoCodigo)
        REFERENCES PartidosFutbol (Codigo) ON DELETE CASCADE,
    INDEX IX_LocalidadesPartido_Partido (PartidoCodigo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 11. FedFutbol: AsientosPartido
-- ============================================================
CREATE TABLE IF NOT EXISTS AsientosPartido (
    CodigoAsiento          VARCHAR(120) NOT NULL,
    Fila                   VARCHAR(10)  NOT NULL,
    Numero                 INT          NOT NULL,
    Estado                 VARCHAR(20)  NOT NULL DEFAULT 'LIBRE',
    TimestampReserva       DATETIME(6)  NULL,
    LocalidadPartidoCodigo VARCHAR(80)  NOT NULL,
    CONSTRAINT PK_AsientosPartido PRIMARY KEY (CodigoAsiento),
    CONSTRAINT FK_AsientosPartido_LocalidadesPartido FOREIGN KEY (LocalidadPartidoCodigo)
        REFERENCES LocalidadesPartido (Codigo) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 12. Banco/Core: BancoClientes
-- ============================================================
CREATE TABLE IF NOT EXISTS BancoClientes (
    Id              CHAR(36)      NOT NULL,
    Cedula          VARCHAR(50)   NOT NULL,
    Nombre          VARCHAR(200)  NOT NULL,
    Apellido        VARCHAR(200)  NOT NULL,
    FechaNacimiento DATETIME(6)   NOT NULL,
    Genero          VARCHAR(50)   NOT NULL,
    Estado          VARCHAR(50)   NOT NULL,
    CONSTRAINT PK_BancoClientes PRIMARY KEY (Id),
    CONSTRAINT UQ_BancoClientes_Cedula UNIQUE (Cedula)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 13. Banco/Core: Cuentas
-- ============================================================
CREATE TABLE IF NOT EXISTS Cuentas (
    Numero    VARCHAR(50)   NOT NULL,
    ClienteId CHAR(36)      NOT NULL,
    Tipo      VARCHAR(50)   NOT NULL,
    Saldo     DECIMAL(18,2) NOT NULL,
    CONSTRAINT PK_Cuentas PRIMARY KEY (Numero),
    CONSTRAINT FK_Cuentas_BancoClientes FOREIGN KEY (ClienteId)
        REFERENCES BancoClientes (Id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 14. Banco/Core: Movimientos
-- ============================================================
CREATE TABLE IF NOT EXISTS Movimientos (
    Codigo       INT           NOT NULL AUTO_INCREMENT,
    CuentaNumero VARCHAR(50)   NOT NULL,
    Tipo         VARCHAR(50)   NOT NULL,
    Monto        DECIMAL(18,2) NOT NULL,
    Fecha        DATETIME(6)   NOT NULL,
    CONSTRAINT PK_Movimientos PRIMARY KEY (Codigo),
    CONSTRAINT FK_Movimientos_Cuentas FOREIGN KEY (CuentaNumero)
        REFERENCES Cuentas (Numero) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 15. Banco/Core: Creditos
-- ============================================================
CREATE TABLE IF NOT EXISTS Creditos (
    Codigo          INT           NOT NULL AUTO_INCREMENT,
    ClienteId       CHAR(36)      NOT NULL,
    Monto           DECIMAL(18,2) NOT NULL,
    PlazoMeses      INT           NOT NULL,
    TasaAnual       DECIMAL(18,2) NOT NULL,
    FechaAprobacion DATETIME(6)   NOT NULL,
    Estado          VARCHAR(50)   NOT NULL,
    CONSTRAINT PK_Creditos PRIMARY KEY (Codigo),
    CONSTRAINT FK_Creditos_BancoClientes FOREIGN KEY (ClienteId)
        REFERENCES BancoClientes (Id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 16. Banco/Core: Amortizaciones
-- ============================================================
CREATE TABLE IF NOT EXISTS Amortizaciones (
    Codigo        INT           NOT NULL AUTO_INCREMENT,
    CreditoCodigo INT           NOT NULL,
    NumeroCuota   INT           NOT NULL,
    ValorCuota    DECIMAL(18,2) NOT NULL,
    FechaPago     DATETIME(6)   NOT NULL,
    CONSTRAINT PK_Amortizaciones PRIMARY KEY (Codigo),
    CONSTRAINT FK_Amortizaciones_Creditos FOREIGN KEY (CreditoCodigo)
        REFERENCES Creditos (Codigo) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- DATOS SEMILLA
-- ============================================================
INSERT IGNORE INTO Paises (Codigo, Nombre, Continente) VALUES
('USA', 'Estados Unidos', 'America'),
('MEX', 'Mexico', 'America'),
('CAN', 'Canada', 'America');

INSERT IGNORE INTO Estadios (Codigo, Nombre, Ciudad, CapacidadTotal, PaisCodigo) VALUES
('EST-001', 'MetLife Stadium', 'New York/New Jersey', 82500, 'USA'),
('EST-002', 'AT&T Stadium', 'Dallas', 80000, 'USA'),
('EST-003', 'Arrowhead Stadium', 'Kansas City', 76416, 'USA'),
('EST-004', 'NRG Stadium', 'Houston', 72220, 'USA'),
('EST-005', 'Mercedes-Benz Stadium', 'Atlanta', 71000, 'USA'),
('EST-006', 'SoFi Stadium', 'Los Angeles', 70240, 'USA'),
('EST-007', 'Lincoln Financial Field', 'Philadelphia', 69796, 'USA'),
('EST-008', 'Lumen Field', 'Seattle', 69000, 'USA'),
('EST-009', 'Levi''s Stadium', 'San Francisco Bay Area', 68500, 'USA'),
('EST-010', 'Gillette Stadium', 'Boston', 65878, 'USA'),
('EST-011', 'Hard Rock Stadium', 'Miami', 64767, 'USA'),
('EST-012', 'Estadio Azteca', 'Ciudad de Mexico', 83264, 'MEX'),
('EST-013', 'Estadio BBVA', 'Monterrey', 53500, 'MEX'),
('EST-014', 'Estadio Akron', 'Guadalajara', 49850, 'MEX'),
('EST-015', 'BC Place', 'Vancouver', 54500, 'CAN'),
('EST-016', 'BMO Field', 'Toronto', 45000, 'CAN');

UPDATE Estadios SET Direccion='1 MetLife Stadium Dr, East Rutherford, NJ 07073, USA', Latitud=40.8136, Longitud=-74.0745 WHERE Codigo='EST-001';
UPDATE Estadios SET Direccion='1 AT&T Way, Arlington, TX 76011, USA', Latitud=32.7473, Longitud=-97.0945 WHERE Codigo='EST-002';
UPDATE Estadios SET Direccion='1 Arrowhead Dr, Kansas City, MO 64129, USA', Latitud=39.0489, Longitud=-94.4839 WHERE Codigo='EST-003';
UPDATE Estadios SET Direccion='NRG Pkwy, Houston, TX 77054, USA', Latitud=29.6847, Longitud=-95.4107 WHERE Codigo='EST-004';
UPDATE Estadios SET Direccion='1 AMB Dr NW, Atlanta, GA 30313, USA', Latitud=33.7554, Longitud=-84.4008 WHERE Codigo='EST-005';
UPDATE Estadios SET Direccion='1001 Stadium Dr, Inglewood, CA 90301, USA', Latitud=33.9535, Longitud=-118.3392 WHERE Codigo='EST-006';
UPDATE Estadios SET Direccion='One Lincoln Financial Field Way, Philadelphia, PA 19148, USA', Latitud=39.9008, Longitud=-75.1675 WHERE Codigo='EST-007';
UPDATE Estadios SET Direccion='800 Occidental Ave S, Seattle, WA 98134, USA', Latitud=47.5952, Longitud=-122.3316 WHERE Codigo='EST-008';
UPDATE Estadios SET Direccion='4900 Marie P DeBartolo Way, Santa Clara, CA 95054, USA', Latitud=37.4033, Longitud=-121.9694 WHERE Codigo='EST-009';
UPDATE Estadios SET Direccion='1 Patriot Pl, Foxborough, MA 02035, USA', Latitud=42.0909, Longitud=-71.2643 WHERE Codigo='EST-010';
UPDATE Estadios SET Direccion='347 Don Shula Dr, Miami Gardens, FL 33056, USA', Latitud=25.9580, Longitud=-80.2389 WHERE Codigo='EST-011';
UPDATE Estadios SET Direccion='Calz. de Tlalpan 3465, Sta. Úrsula Coapa, Coyoacán, 04650 Ciudad de México, México', Latitud=19.3029, Longitud=-99.1505 WHERE Codigo='EST-012';
UPDATE Estadios SET Direccion='Av. Pablo Livas 2011, La Pastora, 67140 Guadalupe, Nuevo León, México', Latitud=25.6692, Longitud=-100.2440 WHERE Codigo='EST-013';
UPDATE Estadios SET Direccion='Circuito J.V.C. 2800, El Bajío, 45014 Zapopan, Jalisco, México', Latitud=20.6829, Longitud=-103.4645 WHERE Codigo='EST-014';
UPDATE Estadios SET Direccion='777 Pacific Blvd, Vancouver, BC V6B 4Y8, Canada', Latitud=49.2768, Longitud=-123.1119 WHERE Codigo='EST-015';
UPDATE Estadios SET Direccion='170 Princes’ Blvd, Toronto, ON M6K 3C3, Canada', Latitud=43.6332, Longitud=-79.4186 WHERE Codigo='EST-016';

-- Numeros 1..104 usados para generar partidos y asientos
CREATE TEMPORARY TABLE tmp_nums (n INT PRIMARY KEY);
INSERT INTO tmp_nums (n)
WITH RECURSIVE seq AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq WHERE n < 104
)
SELECT n FROM seq;

-- 48 selecciones participantes (datos de demostracion)
CREATE TEMPORARY TABLE tmp_equipos (id INT PRIMARY KEY, nombre VARCHAR(100) NOT NULL);
INSERT INTO tmp_equipos (id, nombre) VALUES
(1, 'Mexico'), (2, 'Sudafrica'), (3, 'Corea del Sur'), (4, 'Chequia'),
(5, 'Canada'), (6, 'Bosnia y Herzegovina'), (7, 'Estados Unidos'), (8, 'Paraguay'),
(9, 'Qatar'), (10, 'Suiza'), (11, 'Brasil'), (12, 'Marruecos'),
(13, 'Haiti'), (14, 'Escocia'), (15, 'Australia'), (16, 'Turquia'),
(17, 'Alemania'), (18, 'Curazao'), (19, 'Paises Bajos'), (20, 'Japon'),
(21, 'Costa de Marfil'), (22, 'Ecuador'), (23, 'Suecia'), (24, 'Tunez'),
(25, 'Espana'), (26, 'Cabo Verde'), (27, 'Belgica'), (28, 'Egipto'),
(29, 'Arabia Saudita'), (30, 'Uruguay'), (31, 'Iran'), (32, 'Nueva Zelanda'),
(33, 'Francia'), (34, 'Senegal'), (35, 'Irak'), (36, 'Noruega'),
(37, 'Argentina'), (38, 'Argelia'), (39, 'Austria'), (40, 'Jordania'),
(41, 'Portugal'), (42, 'RD Congo'), (43, 'Inglaterra'), (44, 'Croacia'),
(45, 'Ghana'), (46, 'Panama'), (47, 'Uzbekistan'), (48, 'Colombia');

-- Copia para poder unir la misma tabla temporal dos veces
CREATE TEMPORARY TABLE tmp_equipos2 (id INT PRIMARY KEY, nombre VARCHAR(100) NOT NULL);
INSERT INTO tmp_equipos2 (id, nombre) SELECT id, nombre FROM tmp_equipos;

-- 104 partidos. Fechas futuras relativas a la fecha de carga para que
-- el WS de partidos disponibles siempre tenga resultados.
INSERT IGNORE INTO PartidosFutbol (Codigo, EquipoLocal, EquipoVisitante, FechaHora, EstadioCodigo)
SELECT CONCAT('PAR-', LPAD(n.n, 3, '0')),
       el.nombre,
       ev.nombre,
       TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL (n.n * 3) DAY), '18:00:00'),
       CONCAT('EST-', LPAD(MOD(n.n - 1, 16) + 1, 3, '0'))
FROM tmp_nums n
JOIN tmp_equipos el ON el.id = MOD(n.n - 1, 48) + 1
JOIN tmp_equipos2 ev ON ev.id = MOD(n.n + 23, 48) + 1;

INSERT IGNORE INTO Partidos (Codigo, EquipoLocal, EquipoVisitante, FechaHora, EstadioCodigo)
SELECT CONCAT('PAR-', LPAD(n.n, 3, '0')),
       el.nombre,
       ev.nombre,
       TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL (n.n * 3) DAY), '18:00:00'),
       CONCAT('EST-', LPAD(MOD(n.n - 1, 16) + 1, 3, '0'))
FROM tmp_nums n
JOIN tmp_equipos el ON el.id = MOD(n.n - 1, 48) + 1
JOIN tmp_equipos2 ev ON ev.id = MOD(n.n + 23, 48) + 1;

-- Tipos de localidad usados por ambos sistemas
CREATE TEMPORARY TABLE tmp_tipos (
    id INT PRIMARY KEY,
    descripcion VARCHAR(100) NOT NULL,
    capacidad INT NOT NULL,
    precio DECIMAL(18,2) NOT NULL
);
INSERT INTO tmp_tipos (id, descripcion, capacidad, precio) VALUES
(1, 'VIP', 100, 350.00),
(2, 'Preferente', 300, 180.00),
(3, 'General', 800, 90.00);

-- Localidades de FedFutbol: 3 por partido (312 registros)
INSERT IGNORE INTO LocalidadesPartido
    (Codigo, Descripcion, PartidoCodigo, Capacidad, Disponibilidad, PrecioBase)
SELECT CONCAT('LP-', LPAD(n.n, 3, '0'), '-', t.id),
       t.descripcion,
       CONCAT('PAR-', LPAD(n.n, 3, '0')),
       t.capacidad,
       t.capacidad,
       t.precio
FROM tmp_nums n
CROSS JOIN tmp_tipos t;

-- Asientos de FedFutbol: 20 por localidad de partido
CREATE TEMPORARY TABLE tmp_asientos_fifa (n INT PRIMARY KEY);
INSERT INTO tmp_asientos_fifa (n)
WITH RECURSIVE seq2 AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq2 WHERE n < 20
)
SELECT n FROM seq2;

INSERT IGNORE INTO AsientosPartido
    (CodigoAsiento, Fila, Numero, Estado, LocalidadPartidoCodigo)
SELECT CONCAT(lp.Codigo, '-A', LPAD(a.n, 3, '0')),
       CHAR(64 + CEIL(a.n / 10)),
       a.n,
       'LIBRE',
       lp.Codigo
FROM LocalidadesPartido lp
CROSS JOIN tmp_asientos_fifa a;

-- Localidades de TicketPrem: 3 por estadio (48 registros)
INSERT IGNORE INTO Localidades (Codigo, Descripcion, Capacidad, PrecioBase, EstadioCodigo)
SELECT CONCAT('LOC-', e.Codigo, '-', t.id),
       t.descripcion,
       t.capacidad,
       t.precio,
       e.Codigo
FROM Estadios e
CROSS JOIN tmp_tipos t;

-- Asientos de TicketPrem: 10 por partido/localidad (3120 registros)
CREATE TEMPORARY TABLE tmp_asientos_ticket (n INT PRIMARY KEY);
INSERT INTO tmp_asientos_ticket (n)
WITH RECURSIVE seq3 AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq3 WHERE n < 10
)
SELECT n FROM seq3;

INSERT IGNORE INTO Asientos
    (Codigo, Fila, Numero, Estado, LocalidadCodigo, PartidoCodigo)
SELECT CONCAT('TK-', p.Codigo, '-', l.Codigo, '-', LPAD(a.n, 2, '0')),
       CHAR(64 + CEIL(a.n / 5)),
       a.n,
       'LIBRE',
       l.Codigo,
       p.Codigo
FROM Partidos p
JOIN Localidades l ON l.EstadioCodigo = p.EstadioCodigo
CROSS JOIN tmp_asientos_ticket a;

-- Clientes TicketPrem
INSERT IGNORE INTO Clientes
    (Cedula, Nombre, Apellido, FechaNacimiento, Genero, Telefono, Email, PasswordHash, Rol)
VALUES
('1712345678', 'Juan', 'Perez', '1981-03-15', 'MASCULINO', '0991234567', 'juan.perez@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENTE'),
('1712345679', 'Maria', 'Gomez', '1996-05-20', 'FEMENINO', '0987654321', 'maria.gomez@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENTE'),
('1712345680', 'Pedro', 'Ramirez', '2004-01-10', 'MASCULINO', '0976543210', 'pedro.ramirez@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENTE'),
('1712345681', 'Ana', 'Lopez', '1998-07-22', 'FEMENINO', '0965432109', 'ana.lopez@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENTE'),
('1712345682', 'Carlos', 'Ruiz', '1991-08-05', 'MASCULINO', '0954321098', 'carlos.ruiz@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENTE'),
('1712345683', 'Lucia', 'Torres', '2008-11-02', 'FEMENINO', '0943210987', 'lucia.torres@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENTE'),
('1712345684', 'Diego', 'Vera', '1975-02-18', 'MASCULINO', '0932109876', 'diego.vera@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENTE'),
('1712345685', 'Sofia', 'Mendoza', '1989-09-30', 'FEMENINO', '0921098765', 'sofia.mendoza@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENTE'),
('1712345686', 'Andres', 'Castro', '2000-06-14', 'MASCULINO', '0910987654', 'andres.castro@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENTE'),
('1712345687', 'Valeria', 'Rojas', '1983-12-07', 'FEMENINO', '0909876543', 'valeria.rojas@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENTE');

-- Clientes del core bancario (BancoDB integrado en la misma base)
INSERT IGNORE INTO BancoClientes
    (Id, Cedula, Nombre, Apellido, FechaNacimiento, Genero, Estado)
VALUES
('11111111-1111-1111-1111-111111111111', '1712345678', 'Juan', 'Perez', '1981-03-15', 'MASCULINO', 'ACTIVO'),
('22222222-2222-2222-2222-222222222222', '1712345679', 'Maria', 'Gomez', '1996-05-20', 'FEMENINO', 'ACTIVO'),
('33333333-3333-3333-3333-333333333333', '1712345680', 'Pedro', 'Ramirez', '2004-01-10', 'MASCULINO', 'ACTIVO'),
('44444444-4444-4444-4444-444444444444', '1712345681', 'Ana', 'Lopez', '1998-07-22', 'FEMENINO', 'INACTIVO'),
('55555555-5555-5555-5555-555555555555', '1712345682', 'Carlos', 'Ruiz', '1991-08-05', 'MASCULINO', 'ACTIVO');

INSERT IGNORE INTO Cuentas (Numero, ClienteId, Tipo, Saldo) VALUES
('CTA-1712345678-01', '11111111-1111-1111-1111-111111111111', 'AHORROS', 9500.00),
('CTA-1712345679-01', '22222222-2222-2222-2222-222222222222', 'AHORROS', 4200.00),
('CTA-1712345680-01', '33333333-3333-3333-3333-333333333333', 'CORRIENTE', 1800.00),
('CTA-1712345681-01', '44444444-4444-4444-4444-444444444444', 'AHORROS', 2500.00),
('CTA-1712345682-01', '55555555-5555-5555-5555-555555555555', 'AHORROS', 12000.00);

SELECT 'Esquema unificado TicketPremium FIFA 2026 cargado correctamente.' AS mensaje;
