-- Extension aditiva de agencias para el servidor bancario y QR del merge.
-- No elimina ni modifica usuarios, cuentas, pagos o agencias existentes.
USE eurekabank_db;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS agencias (
    id_agencia BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(15) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    ciudad VARCHAR(80) NOT NULL,
    provincia VARCHAR(80) NOT NULL,
    telefono VARCHAR(20),
    correo VARCHAR(120),
    latitud DECIMAL(10,7) NOT NULL,
    longitud DECIMAL(10,7) NOT NULL,
    horario VARCHAR(150),
    servicios VARCHAR(500),
    estado ENUM('ACTIVA','INACTIVA')
        NOT NULL DEFAULT 'ACTIVA',
    fecha_registro TIMESTAMP
        DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_agencia_estado (estado)
) ENGINE=InnoDB;

-- Datos ficticios de demostracion; solo se cargan cuando agencias esta vacia.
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
