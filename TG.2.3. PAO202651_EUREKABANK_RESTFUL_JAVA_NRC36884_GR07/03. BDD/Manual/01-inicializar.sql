-- EUREKABANK: INICIALIZACION COMPLETA PARA MYSQL 8.0
-- ATENCION: este script elimina eurekabank_db y vuelve a crear sus datos demo.
-- Ejecutar el archivo completo con un usuario administrador de MySQL.
-- Es la misma estructura que usan los servidores Java SOAP y RESTful.
SET NAMES utf8mb4;
DROP DATABASE IF EXISTS eurekabank_db;
CREATE DATABASE eurekabank_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE eurekabank_db;

SET NAMES utf8mb4;

CREATE TABLE `ROL` (
  `ROL_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ROL_NOMBRE` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`ROL_ID`),
  UNIQUE KEY `UK_ROL_NOMBRE` (`ROL_NOMBRE`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `SUCURSAL` (
  `SUCURSAL_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `SUCURSAL_NOMBRE` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`SUCURSAL_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `agencias` (
  `id_agencia` bigint NOT NULL AUTO_INCREMENT,
  `codigo` varchar(15) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `direccion` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ciudad` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `provincia` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `telefono` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `correo` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `latitud` decimal(10,7) NOT NULL,
  `longitud` decimal(10,7) NOT NULL,
  `horario` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `servicios` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estado` enum('ACTIVA','INACTIVA') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVA',
  `fecha_registro` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_agencia`),
  UNIQUE KEY `codigo` (`codigo`),
  KEY `idx_agencia_estado` (`estado`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `CUENTA` (
  `CUENTA_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `CUENTA_NUMERO` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `SUCURSAL_ID` varchar(36) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `CUENTA_SALDO` decimal(15,2) NOT NULL,
  `CUENTA_ESTADO` varchar(24) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`CUENTA_ID`),
  UNIQUE KEY `UK_CUENTA_NUMERO` (`CUENTA_NUMERO`),
  KEY `FK_CUENTA_SUCURSAL` (`SUCURSAL_ID`),
  CONSTRAINT `FK_CUENTA_SUCURSAL` FOREIGN KEY (`SUCURSAL_ID`) REFERENCES `SUCURSAL` (`SUCURSAL_ID`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `USUARIO` (
  `USUARIO_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ROL_ID` varchar(36) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `USUARIO_NOMBRE` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `USUARIO_APELLIDO` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `USUARIO_TELEFONO` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `USUARIO_USUARIO` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `USUARIO_CONTRASEANIA` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`USUARIO_ID`),
  UNIQUE KEY `UK_USUARIO_USUARIO` (`USUARIO_USUARIO`),
  KEY `FK_USUARIO_ROL` (`ROL_ID`),
  CONSTRAINT `FK_USUARIO_ROL` FOREIGN KEY (`ROL_ID`) REFERENCES `ROL` (`ROL_ID`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `ESTABLECIMIENTO` (
  `ESTABLECIMIENTO_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ESTABLECIMIENTO_NOMBRE` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ESTABLECIMIENTO_RUC` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ESTABLECIMIENTO_DIRECCION` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ESTABLECIMIENTO_TELEFONO` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ESTABLECIMIENTO_CORREO` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `CUENTA_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ESTABLECIMIENTO_ESTADO` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVO',
  `ESTABLECIMIENTO_CREADO_EN` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ESTABLECIMIENTO_ID`),
  UNIQUE KEY `UK_ESTABLECIMIENTO_RUC` (`ESTABLECIMIENTO_RUC`),
  UNIQUE KEY `UK_ESTABLECIMIENTO_CUENTA` (`CUENTA_ID`),
  CONSTRAINT `FK_ESTABLECIMIENTO_CUENTA` FOREIGN KEY (`CUENTA_ID`) REFERENCES `CUENTA` (`CUENTA_ID`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `PERTENECE` (
  `CUENTA_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `USUARIO_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`CUENTA_ID`,`USUARIO_ID`),
  KEY `FK_PERTENECE_USUARIO` (`USUARIO_ID`),
  CONSTRAINT `FK_PERTENECE_CUENTA` FOREIGN KEY (`CUENTA_ID`) REFERENCES `CUENTA` (`CUENTA_ID`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `FK_PERTENECE_USUARIO` FOREIGN KEY (`USUARIO_ID`) REFERENCES `USUARIO` (`USUARIO_ID`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `TOKEN` (
  `TOKEN_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TOKEN_TOKEN` varchar(124) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TOKEN_ESTADO` varchar(24) COLLATE utf8mb4_unicode_ci NOT NULL,
  `USUARIO_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TOKEN_CREADO_EN` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`TOKEN_ID`),
  KEY `FK_TOKEN_USUARIO` (`USUARIO_ID`),
  CONSTRAINT `FK_TOKEN_USUARIO` FOREIGN KEY (`USUARIO_ID`) REFERENCES `USUARIO` (`USUARIO_ID`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `TRANSACCION` (
  `TRANSACCION_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `CUENTA_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TRANSACCION_SALDO` decimal(15,2) NOT NULL,
  `TRANSACCION_TIPO` varchar(48) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TRANSACCION_SALDO_ANTERIOR` decimal(15,2) NOT NULL,
  `TRANSACCION_SALDO_POSTERIOR` decimal(15,2) NOT NULL,
  `TRANSACCION_CREADO_EN` datetime NOT NULL,
  `TRANSACCION_CREADO_POR` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`TRANSACCION_ID`),
  KEY `FK_TRANSACCION_CUENTA` (`CUENTA_ID`),
  CONSTRAINT `FK_TRANSACCION_CUENTA` FOREIGN KEY (`CUENTA_ID`) REFERENCES `CUENTA` (`CUENTA_ID`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `CODIGO_QR` (
  `QR_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ESTABLECIMIENTO_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `QR_TOKEN` char(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `QR_ESTADO` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVO',
  `QR_CREADO_EN` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `QR_EXPIRA_EN` datetime DEFAULT NULL,
  PRIMARY KEY (`QR_ID`),
  UNIQUE KEY `UK_QR_TOKEN` (`QR_TOKEN`),
  KEY `FK_QR_ESTABLECIMIENTO` (`ESTABLECIMIENTO_ID`),
  CONSTRAINT `FK_QR_ESTABLECIMIENTO` FOREIGN KEY (`ESTABLECIMIENTO_ID`) REFERENCES `ESTABLECIMIENTO` (`ESTABLECIMIENTO_ID`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `PAGO` (
  `PAGO_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `PAGO_REFERENCIA` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `USUARIO_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `CUENTA_ORIGEN_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ESTABLECIMIENTO_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `QR_ID` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `PAGO_IMPORTE` decimal(15,2) NOT NULL,
  `PAGO_MONEDA` char(3) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'USD',
  `PAGO_ESTADO` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'CONFIRMADO',
  `PAGO_CLAVE_IDEMPOTENCIA` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `PAGO_FECHA_PAGO` datetime DEFAULT NULL,
  `PAGO_CREADO_EN` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`PAGO_ID`),
  UNIQUE KEY `UK_PAGO_REFERENCIA` (`PAGO_REFERENCIA`),
  UNIQUE KEY `UK_PAGO_IDEMPOTENCIA` (`PAGO_CLAVE_IDEMPOTENCIA`),
  KEY `FK_PAGO_USUARIO` (`USUARIO_ID`),
  KEY `FK_PAGO_CUENTA` (`CUENTA_ORIGEN_ID`),
  KEY `FK_PAGO_ESTABLECIMIENTO` (`ESTABLECIMIENTO_ID`),
  KEY `FK_PAGO_QR` (`QR_ID`),
  CONSTRAINT `FK_PAGO_CUENTA` FOREIGN KEY (`CUENTA_ORIGEN_ID`) REFERENCES `CUENTA` (`CUENTA_ID`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `FK_PAGO_ESTABLECIMIENTO` FOREIGN KEY (`ESTABLECIMIENTO_ID`) REFERENCES `ESTABLECIMIENTO` (`ESTABLECIMIENTO_ID`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `FK_PAGO_QR` FOREIGN KEY (`QR_ID`) REFERENCES `CODIGO_QR` (`QR_ID`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `FK_PAGO_USUARIO` FOREIGN KEY (`USUARIO_ID`) REFERENCES `USUARIO` (`USUARIO_ID`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `CHK_PAGO_IMPORTE` CHECK ((`PAGO_IMPORTE` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- DATOS INICIALES: roles, usuarios, cuentas, comercio, QR y pago de ejemplo.
use eurekabank_db;
set names utf8mb4;

/* Roles */
insert into ROL (ROL_ID, ROL_NOMBRE) values
   ('a87b1b30-dede-473d-8ebd-fc397c6cd2be', 'ADMIN'),
   ('5bd2b9c5-37e3-47ea-b1f9-4fea40a5e841', 'CLIENTE'),
   ('7ffd5c6a-4903-49cc-a0c9-a64a24b5c5c7', 'CAJERO');

/* Sucursales */
insert into SUCURSAL (SUCURSAL_ID, SUCURSAL_NOMBRE) values
   ('c3ff12d2-b6b9-4657-90f4-5c63d49841b3', 'Sucursal Quito Norte'),
   ('a55fbee6-fe6a-4d82-809a-381787ccaade', 'Sucursal Guayaquil Centro'),
   ('33039bda-e9a6-4e0a-9b39-823863425d3c', 'Sucursal Cuenca El Batan');

/* Usuarios: administrador, cajero, clientes y comercio */
insert into USUARIO
   (USUARIO_ID, ROL_ID, USUARIO_NOMBRE, USUARIO_APELLIDO,
    USUARIO_TELEFONO, USUARIO_USUARIO, USUARIO_CONTRASEANIA) values
   ('77874037-b936-41bf-9195-2eb6e4267bd6', 'a87b1b30-dede-473d-8ebd-fc397c6cd2be',
    'MONSTER', 'ADMINISTRADOR', '0999999999', 'MONSTER', ''),
   ('c0b0d5c0-4c8f-4b3f-9a6e-1f2a3b4c5d6e', '7ffd5c6a-4903-49cc-a0c9-a64a24b5c5c7',
    'ANA', 'CAJERA DEMO', '0990000000', 'CAJERO1', ''),
   ('6ab15134-c789-48dd-bd57-53bc23611d04', '5bd2b9c5-37e3-47ea-b1f9-4fea40a5e841',
    'MATIAS SEBASTIAN', 'TORRES VILLACIS', '0998123456', 'CLIENTE1', ''),
   ('a75ead9c-db78-49ed-a41d-0b059c1af6fb', '5bd2b9c5-37e3-47ea-b1f9-4fea40a5e841',
    'VALENTINA SOFIA', 'RAMIREZ LEON', '0987456123', 'CLIENTE2', ''),
   ('e4f5a6b7-c8d9-4e0f-8a1b-2c3d4e5f6a7b', '5bd2b9c5-37e3-47ea-b1f9-4fea40a5e841',
    'SUPERMERCADO', 'DEMO PICHINCHA', '022345678', 'COMERCIO1', '');

/* Cuentas: clientes y cuenta receptora del comercio */
insert into CUENTA
   (CUENTA_ID, CUENTA_NUMERO, SUCURSAL_ID, CUENTA_SALDO, CUENTA_ESTADO) values
   ('1861a565-3b19-4efe-baa9-e8f964578e5f', '1000000001', 'c3ff12d2-b6b9-4657-90f4-5c63d49841b3', 454.50, 'ACTIVA'),
   ('f3ec0bbd-ecb5-4fc4-95f5-aeebb328c1d2', '1000000002', 'a55fbee6-fe6a-4d82-809a-381787ccaade', 2480.30, 'ACTIVA'),
   ('0c1e2d3f-4a5b-4c6d-8e7f-9a0b1c2d3e4f', '1000000003', '33039bda-e9a6-4e0a-9b39-823863425d3c', 5000.00, 'ACTIVA'),
   ('7a8b9c0d-1e2f-4a3b-8c4d-5e6f7a8b9c0d', '1000000004', 'c3ff12d2-b6b9-4657-90f4-5c63d49841b3', 1045.50, 'ACTIVA'),
   ('6a224226-10d3-4de9-b8dc-2215ce346c03', '1000000006', '33039bda-e9a6-4e0a-9b39-823863425d3c', 25.00, 'INACTIVA');

/* Propiedad de cuentas */
insert into PERTENECE (CUENTA_ID, USUARIO_ID) values
   ('1861a565-3b19-4efe-baa9-e8f964578e5f', '6ab15134-c789-48dd-bd57-53bc23611d04'),
   ('f3ec0bbd-ecb5-4fc4-95f5-aeebb328c1d2', 'a75ead9c-db78-49ed-a41d-0b059c1af6fb'),
   ('0c1e2d3f-4a5b-4c6d-8e7f-9a0b1c2d3e4f', '6ab15134-c789-48dd-bd57-53bc23611d04'),
   ('7a8b9c0d-1e2f-4a3b-8c4d-5e6f7a8b9c0d', 'e4f5a6b7-c8d9-4e0f-8a1b-2c3d4e5f6a7b'),
   ('6a224226-10d3-4de9-b8dc-2215ce346c03', '6ab15134-c789-48dd-bd57-53bc23611d04');

/* Contrasenas SHA-256, mismo algoritmo que LoginServicio */
update USUARIO set USUARIO_CONTRASEANIA = lower(sha2('MONSTER9', 256))      where USUARIO_USUARIO = 'MONSTER';
update USUARIO set USUARIO_CONTRASEANIA = lower(sha2('Cajero1*2026', 256))  where USUARIO_USUARIO = 'CAJERO1';
update USUARIO set USUARIO_CONTRASEANIA = lower(sha2('Cliente1*2026', 256)) where USUARIO_USUARIO = 'CLIENTE1';
update USUARIO set USUARIO_CONTRASEANIA = lower(sha2('Cliente2*2026', 256)) where USUARIO_USUARIO = 'CLIENTE2';
update USUARIO set USUARIO_CONTRASEANIA = lower(sha2('Comercio1*2026', 256)) where USUARIO_USUARIO = 'COMERCIO1';

/* Establecimiento comercial de prueba */
insert into ESTABLECIMIENTO
   (ESTABLECIMIENTO_ID, ESTABLECIMIENTO_NOMBRE, ESTABLECIMIENTO_RUC,
    ESTABLECIMIENTO_DIRECCION, ESTABLECIMIENTO_TELEFONO, ESTABLECIMIENTO_CORREO,
    CUENTA_ID, ESTABLECIMIENTO_ESTADO) values
   ('11111111-1111-4111-8111-111111111111', 'Supermercado Demo Pichincha',
    '1799999999001', 'Av. Principal y Calle Central, Quito', '022345678',
    'pagos@eurekabank.example', '7a8b9c0d-1e2f-4a3b-8c4d-5e6f7a8b9c0d', 'ACTIVO');

/* Codigos QR: vigente, expirado e inactivo */
insert into CODIGO_QR
   (QR_ID, ESTABLECIMIENTO_ID, QR_TOKEN, QR_ESTADO, QR_CREADO_EN, QR_EXPIRA_EN) values
   ('22222222-2222-4222-8222-222222222222', '11111111-1111-4111-8111-111111111111',
    'ba63ecb3-05b2-533a-93d5-eb886e577b22', 'ACTIVO', '2026-01-01 09:00:00', '2099-12-31 23:59:59'),
   ('33333333-3333-4333-8333-333333333333', '11111111-1111-4111-8111-111111111111',
    'ebc9d300-c62b-5633-a6bc-a6f38c44af03', 'ACTIVO', '2020-01-01 09:00:00', '2020-01-02 09:00:00'),
   ('44444444-4444-4444-8444-444444444444', '11111111-1111-4111-8111-111111111111',
    '0cb5532b-3289-58e5-9ab4-117ce16a1b8b', 'INACTIVO', '2026-01-01 09:00:00', null);

/* Pago QR confirmado de ejemplo */
insert into PAGO
   (PAGO_ID, PAGO_REFERENCIA, USUARIO_ID, CUENTA_ORIGEN_ID, ESTABLECIMIENTO_ID,
    QR_ID, PAGO_IMPORTE, PAGO_MONEDA, PAGO_ESTADO, PAGO_CLAVE_IDEMPOTENCIA,
    PAGO_FECHA_PAGO, PAGO_CREADO_EN) values
   ('55555555-5555-4555-8555-555555555555', 'DEMO-PAGO-0001',
    '6ab15134-c789-48dd-bd57-53bc23611d04', '1861a565-3b19-4efe-baa9-e8f964578e5f',
    '11111111-1111-4111-8111-111111111111', '22222222-2222-4222-8222-222222222222',
    45.50, 'USD', 'CONFIRMADO', 'DEMO-local-pago-0001',
    '2026-11-25 10:00:00', '2026-11-25 10:00:00');

/* Movimientos del pago de ejemplo */
insert into TRANSACCION
   (TRANSACCION_ID, CUENTA_ID, TRANSACCION_SALDO, TRANSACCION_TIPO,
    TRANSACCION_SALDO_ANTERIOR, TRANSACCION_SALDO_POSTERIOR,
    TRANSACCION_CREADO_EN, TRANSACCION_CREADO_POR) values
   ('66666666-6666-4666-8666-666666666666', '1861a565-3b19-4efe-baa9-e8f964578e5f',
    45.50, 'PAGO_QR_SALIDA#DEMO-PAGO-0001', 500.00, 454.50,
    '2026-11-25 10:00:00', '6ab15134-c789-48dd-bd57-53bc23611d04'),
   ('77777777-7777-4777-8777-777777777777', '7a8b9c0d-1e2f-4a3b-8c4d-5e6f7a8b9c0d',
    45.50, 'PAGO_QR_ENTRADA#DEMO-PAGO-0001', 1000.00, 1045.50,
    '2026-11-25 10:00:00', '6ab15134-c789-48dd-bd57-53bc23611d04');


-- NUEVE AGENCIAS DE DEMOSTRACION: ocho activas y una inactiva.
INSERT INTO agencias (id_agencia, codigo, nombre, direccion, ciudad, provincia, telefono, correo, latitud, longitud, horario, servicios, estado, fecha_registro)
SELECT * FROM (
  SELECT 1 AS c0, 'PIC-001' AS c1, 'Agencia Demo Quito La Carolina' AS c2, 'Sector de prueba Quito La Carolina' AS c3, 'Quito' AS c4, 'Pichincha' AS c5, '020000000' AS c6, 'pic-001@eurekabank.example' AS c7, -0.1854 AS c8, -78.4842 AS c9, 'Lun-Vie 09:00-17:00' AS c10, 'Caja, cuentas, cajero automatico' AS c11, 'ACTIVA' AS c12, '2026-11-25 09:00:00' AS c13
  UNION ALL SELECT 2, 'PIC-002', 'Agencia Demo Quito Centro', 'Sector de prueba Quito Centro', 'Quito', 'Pichincha', '020000000', 'pic-002@eurekabank.example', -0.22, -78.512, 'Lun-Vie 09:00-17:00', 'Caja, cuentas, cajero automatico', 'ACTIVA', '2026-11-25 09:00:00'
  UNION ALL SELECT 3, 'PIC-003', 'Agencia Demo Cumbaya', 'Sector de prueba Cumbaya', 'Cumbaya', 'Pichincha', '020000000', 'pic-003@eurekabank.example', -0.2001, -78.4291, 'Lun-Vie 09:00-17:00', 'Caja, cuentas, cajero automatico', 'ACTIVA', '2026-11-25 09:00:00'
  UNION ALL SELECT 4, 'PIC-004', 'Agencia Demo Tumbaco', 'Sector de prueba Tumbaco', 'Tumbaco', 'Pichincha', '020000000', 'pic-004@eurekabank.example', -0.211, -78.4019, 'Lun-Vie 09:00-17:00', 'Caja, cuentas, cajero automatico', 'ACTIVA', '2026-11-25 09:00:00'
  UNION ALL SELECT 5, 'PIC-005', 'Agencia Demo Sangolqui', 'Sector de prueba Sangolqui', 'Sangolqui', 'Pichincha', '020000000', 'pic-005@eurekabank.example', -0.334, -78.452, 'Lun-Vie 09:00-17:00', 'Caja, cuentas, cajero automatico', 'ACTIVA', '2026-11-25 09:00:00'
  UNION ALL SELECT 6, 'PIC-006', 'Agencia Demo Machachi', 'Sector de prueba Machachi', 'Machachi', 'Pichincha', '020000000', 'pic-006@eurekabank.example', -0.5104, -78.5671, 'Lun-Vie 09:00-17:00', 'Caja, cuentas, cajero automatico', 'ACTIVA', '2026-11-25 09:00:00'
  UNION ALL SELECT 7, 'PIC-007', 'Agencia Demo Cayambe', 'Sector de prueba Cayambe', 'Cayambe', 'Pichincha', '020000000', 'pic-007@eurekabank.example', 0.0418, -78.1452, 'Lun-Vie 09:00-17:00', 'Caja, cuentas, cajero automatico', 'ACTIVA', '2026-11-25 09:00:00'
  UNION ALL SELECT 8, 'PIC-008', 'Agencia Demo San Miguel de los Bancos', 'Sector de prueba San Miguel de los Bancos', 'San Miguel de los Bancos', 'Pichincha', '020000000', 'pic-008@eurekabank.example', 0.025, -78.895, 'Lun-Vie 09:00-17:00', 'Caja, cuentas, cajero automatico', 'ACTIVA', '2026-11-25 09:00:00'
  UNION ALL SELECT 9, 'PIC-009', 'Agencia Demo Pedro Vicente Maldonado', 'Sector de prueba Pedro Vicente Maldonado', 'Pedro Vicente Maldonado', 'Pichincha', '020000000', 'pic-009@eurekabank.example', 0.083, -79.052, 'Lun-Vie 09:00-17:00', 'Caja, cuentas, cajero automatico', 'INACTIVA', '2026-11-25 09:00:00'
) AS demo WHERE NOT EXISTS (SELECT 1 FROM agencias);


-- Usuario de conexion de los servidores Java (no es el usuario de la banca).
CREATE USER IF NOT EXISTS 'MONSTER'@'%' IDENTIFIED BY 'MONSTER9';
ALTER USER 'MONSTER'@'%' IDENTIFIED BY 'MONSTER9';
GRANT SELECT, INSERT, UPDATE, DELETE ON eurekabank_db.* TO 'MONSTER'@'%';
