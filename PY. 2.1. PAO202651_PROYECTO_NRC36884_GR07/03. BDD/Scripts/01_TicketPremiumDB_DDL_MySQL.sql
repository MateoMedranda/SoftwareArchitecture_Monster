CREATE DATABASE IF NOT EXISTS TicketPremiumDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE TicketPremiumDB;

-- ============================================================
-- 1. Paises
-- ============================================================
CREATE TABLE IF NOT EXISTS Paises (
    Codigo        VARCHAR(10)    NOT NULL,
    Nombre        VARCHAR(100)   NOT NULL,
    Continente    VARCHAR(50)    NULL,
    CONSTRAINT PK_Paises PRIMARY KEY (Codigo)
) ENGINE=InnoDB;

-- ============================================================
-- 2. Estadios
-- ============================================================
CREATE TABLE IF NOT EXISTS Estadios (
    Codigo         VARCHAR(10)    NOT NULL,
    Nombre         VARCHAR(100)   NOT NULL,
    Ciudad         VARCHAR(100)   NULL,
    Direccion      VARCHAR(200)   NULL,
    CapacidadTotal INT            NOT NULL,
    PaisCodigo     VARCHAR(10)    NOT NULL,
    Latitud        DECIMAL(10,7)  NULL,
    Longitud       DECIMAL(10,7)  NULL,
    CONSTRAINT PK_Estadios PRIMARY KEY (Codigo),
    CONSTRAINT FK_Estadios_Paises FOREIGN KEY (PaisCodigo)
        REFERENCES Paises (Codigo)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- 3. Localidades
-- ============================================================
CREATE TABLE IF NOT EXISTS Localidades (
    Codigo         VARCHAR(10)    NOT NULL,
    Descripcion    VARCHAR(100)   NULL,
    Capacidad      INT            NOT NULL,
    PrecioBase     DECIMAL(18,2)  NOT NULL,
    EstadioCodigo  VARCHAR(10)    NOT NULL,
    CONSTRAINT PK_Localidades PRIMARY KEY (Codigo),
    CONSTRAINT FK_Localidades_Estadios FOREIGN KEY (EstadioCodigo)
        REFERENCES Estadios (Codigo)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- 4. Partidos
-- ============================================================
CREATE TABLE IF NOT EXISTS Partidos (
    Codigo         VARCHAR(10)    NOT NULL,
    EquipoLocal    VARCHAR(100)   NOT NULL,
    EquipoVisitante VARCHAR(100)  NOT NULL,
    FechaHora      DATETIME(6)    NOT NULL,
    EstadioCodigo  VARCHAR(10)    NOT NULL,
    CONSTRAINT PK_Partidos PRIMARY KEY (Codigo),
    CONSTRAINT FK_Partidos_Estadios FOREIGN KEY (EstadioCodigo)
        REFERENCES Estadios (Codigo)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- 5. Clientes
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
) ENGINE=InnoDB;

-- ============================================================
-- 6. Asientos
-- ============================================================
CREATE TABLE IF NOT EXISTS Asientos (
    Codigo          VARCHAR(20)    NOT NULL,
    Fila            VARCHAR(5)     NULL,
    Numero          INT            NOT NULL,
    Estado          VARCHAR(20)    NULL DEFAULT 'LIBRE',
    TimestampReserva DATETIME(6)  NULL,
    LocalidadCodigo VARCHAR(10)    NOT NULL,
    PartidoCodigo   VARCHAR(10)    NOT NULL,
    CONSTRAINT PK_Asientos PRIMARY KEY (Codigo),
    CONSTRAINT FK_Asientos_Localidades FOREIGN KEY (LocalidadCodigo)
        REFERENCES Localidades (Codigo)
        ON DELETE CASCADE,
    CONSTRAINT FK_Asientos_Partidos FOREIGN KEY (PartidoCodigo)
        REFERENCES Partidos (Codigo)
        ON DELETE NO ACTION
) ENGINE=InnoDB;

-- ============================================================
-- 7. Facturas
-- ============================================================
CREATE TABLE IF NOT EXISTS Facturas (
    Numero       VARCHAR(30)    NOT NULL,
    Fecha        DATETIME(6)    NOT NULL,
    Subtotal     DECIMAL(18,2)  NOT NULL,
    Descuento    DECIMAL(18,2)  NOT NULL,
    Iva          DECIMAL(18,2)  NOT NULL,
    Total        DECIMAL(18,2)  NOT NULL,
    MetodoPago   VARCHAR(30)    NULL,
    ClienteCedula VARCHAR(20)   NOT NULL,
    CONSTRAINT PK_Facturas PRIMARY KEY (Numero),
    CONSTRAINT FK_Facturas_Clientes FOREIGN KEY (ClienteCedula)
        REFERENCES Clientes (Cedula)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- 8. DetallesFactura
-- ============================================================
CREATE TABLE IF NOT EXISTS DetallesFactura (
    Id             INT            NOT NULL AUTO_INCREMENT,
    FacturaNumero  VARCHAR(30)    NOT NULL,
    AsientoCodigo  VARCHAR(20)    NOT NULL,
    PrecioUnitario DECIMAL(18,2)  NOT NULL,
    CONSTRAINT PK_DetallesFactura PRIMARY KEY (Id),
    CONSTRAINT FK_DetallesFactura_Facturas FOREIGN KEY (FacturaNumero)
        REFERENCES Facturas (Numero)
        ON DELETE CASCADE,
    CONSTRAINT FK_DetallesFactura_Asientos FOREIGN KEY (AsientoCodigo)
        REFERENCES Asientos (Codigo)
        ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS PagosQR (
    Id                 VARCHAR(36)   NOT NULL,
    FacturaNumero      VARCHAR(40)   NOT NULL,
    Importe            DECIMAL(18,2) NOT NULL,
    Moneda             VARCHAR(3)    NOT NULL,
    Estado             VARCHAR(20)   NOT NULL,
    Payload            TEXT          NOT NULL,
    FechaCreacion      DATETIME(6)   NOT NULL,
    FechaExpiracion    DATETIME(6)   NOT NULL,
    FechaConfirmacion  DATETIME(6)   NULL,
    CONSTRAINT PK_PagosQR PRIMARY KEY (Id),
    CONSTRAINT FK_PagosQR_Facturas FOREIGN KEY (FacturaNumero)
        REFERENCES Facturas (Numero) ON DELETE CASCADE,
    INDEX IX_PagosQR_Factura (FacturaNumero),
    INDEX IX_PagosQR_Estado_Expiracion (Estado, FechaExpiracion)
) ENGINE=InnoDB;

SELECT 'DDL TicketPremiumDB (MySQL) ejecutado correctamente.' AS mensaje;
