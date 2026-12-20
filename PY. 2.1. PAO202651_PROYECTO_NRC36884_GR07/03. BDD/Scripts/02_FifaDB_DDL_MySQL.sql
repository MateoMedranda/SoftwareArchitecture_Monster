CREATE DATABASE IF NOT EXISTS FifaDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE FifaDB;

-- ============================================================
-- 1. PartidosFutbol
-- ============================================================
CREATE TABLE IF NOT EXISTS PartidosFutbol (
    Codigo         VARCHAR(50)   NOT NULL,
    EquipoLocal    VARCHAR(100)  NOT NULL,
    EquipoVisitante VARCHAR(100) NOT NULL,
    FechaHora      DATETIME(6)   NOT NULL,
    EstadioCodigo  VARCHAR(50)   NOT NULL,
    CONSTRAINT PK_PartidosFutbol PRIMARY KEY (Codigo)
) ENGINE=InnoDB;

-- ============================================================
-- 2. LocalidadesPartido
-- ============================================================
CREATE TABLE IF NOT EXISTS LocalidadesPartido (
    Codigo         VARCHAR(50)   NOT NULL,
    Descripcion    VARCHAR(100)  NOT NULL,
    PartidoCodigo  VARCHAR(50)   NOT NULL,
    Capacidad      INT           NOT NULL,
    PrecioBase     DECIMAL(18,2) NOT NULL,
    CONSTRAINT PK_LocalidadesPartido PRIMARY KEY (Codigo),
    CONSTRAINT FK_LocalidadesPartido_PartidosFutbol FOREIGN KEY (PartidoCodigo)
        REFERENCES PartidosFutbol (Codigo)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- 3. Asientos
-- ============================================================
CREATE TABLE IF NOT EXISTS Asientos (
    CodigoAsiento         VARCHAR(50)   NOT NULL,
    Fila                  VARCHAR(10)   NOT NULL,
    Numero                INT           NOT NULL,
    Estado                VARCHAR(20)   NOT NULL DEFAULT 'LIBRE',
    TimestampReserva      DATETIME(6)   NULL,
    LocalidadPartidoCodigo VARCHAR(50)   NOT NULL,
    CONSTRAINT PK_Asientos PRIMARY KEY (CodigoAsiento),
    CONSTRAINT FK_Asientos_LocalidadesPartido FOREIGN KEY (LocalidadPartidoCodigo)
        REFERENCES LocalidadesPartido (Codigo)
        ON DELETE CASCADE
) ENGINE=InnoDB;

SELECT 'DDL FifaDB (MySQL) ejecutado correctamente.' AS mensaje;
