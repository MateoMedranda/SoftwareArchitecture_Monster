CREATE DATABASE IF NOT EXISTS BancoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE BancoDB;

-- ============================================================
-- 1. Clientes
-- ============================================================
CREATE TABLE IF NOT EXISTS Clientes (
    Id                CHAR(36)      NOT NULL DEFAULT (UUID()),
    Cedula            VARCHAR(50)   NOT NULL,
    Nombre            VARCHAR(200)  NOT NULL,
    Apellido          VARCHAR(200)  NOT NULL,
    FechaNacimiento   DATETIME(6)   NOT NULL,
    Genero            VARCHAR(50)   NOT NULL,
    Estado            VARCHAR(50)   NOT NULL,
    CONSTRAINT PK_Clientes PRIMARY KEY (Id),
    CONSTRAINT UQ_Clientes_Cedula UNIQUE (Cedula)
) ENGINE=InnoDB;

-- ============================================================
-- 2. Cuentas
-- ============================================================
CREATE TABLE IF NOT EXISTS Cuentas (
    Numero   VARCHAR(50)   NOT NULL,
    ClienteId CHAR(36)     NOT NULL,
    Tipo     VARCHAR(50)   NOT NULL,
    Saldo    DECIMAL(18,2) NOT NULL,
    CONSTRAINT PK_Cuentas PRIMARY KEY (Numero),
    CONSTRAINT FK_Cuentas_Clientes FOREIGN KEY (ClienteId)
        REFERENCES Clientes (Id)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- 3. Movimientos
-- ============================================================
CREATE TABLE IF NOT EXISTS Movimientos (
    Codigo      INT            NOT NULL AUTO_INCREMENT,
    CuentaNumero VARCHAR(50)   NOT NULL,
    Tipo        VARCHAR(50)   NOT NULL,
    Monto       DECIMAL(18,2) NOT NULL,
    Fecha       DATETIME(6)   NOT NULL,
    CONSTRAINT PK_Movimientos PRIMARY KEY (Codigo),
    CONSTRAINT FK_Movimientos_Cuentas FOREIGN KEY (CuentaNumero)
        REFERENCES Cuentas (Numero)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- 4. Creditos
-- ============================================================
CREATE TABLE IF NOT EXISTS Creditos (
    Codigo         INT            NOT NULL AUTO_INCREMENT,
    ClienteId      CHAR(36)       NOT NULL,
    Monto          DECIMAL(18,2)  NOT NULL,
    PlazoMeses     INT            NOT NULL,
    TasaAnual      DECIMAL(18,2)  NOT NULL,
    FechaAprobacion DATETIME(6)   NOT NULL,
    Estado         VARCHAR(50)    NOT NULL,
    CONSTRAINT PK_Creditos PRIMARY KEY (Codigo),
    CONSTRAINT FK_Creditos_Clientes FOREIGN KEY (ClienteId)
        REFERENCES Clientes (Id)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- 5. Amortizaciones
-- ============================================================
CREATE TABLE IF NOT EXISTS Amortizaciones (
    Codigo        INT            NOT NULL AUTO_INCREMENT,
    CreditoCodigo INT            NOT NULL,
    NumeroCuota   INT            NOT NULL,
    ValorCuota    DECIMAL(18,2)  NOT NULL,
    FechaPago     DATETIME(6)    NOT NULL,
    CONSTRAINT PK_Amortizaciones PRIMARY KEY (Codigo),
    CONSTRAINT FK_Amortizaciones_Creditos FOREIGN KEY (CreditoCodigo)
        REFERENCES Creditos (Codigo)
        ON DELETE CASCADE
) ENGINE=InnoDB;

SELECT 'DDL BancoDB (MySQL) ejecutado correctamente.' AS mensaje;
