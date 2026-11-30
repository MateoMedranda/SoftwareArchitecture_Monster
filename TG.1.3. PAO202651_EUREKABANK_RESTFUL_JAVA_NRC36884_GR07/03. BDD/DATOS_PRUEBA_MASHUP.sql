-- Datos ficticios del taller. Coordenadas aproximadas de Pichincha.
-- No representan agencias reales. Hashes BCrypt validos para las claves demo.
-- Carga inicial atomica: si alguna de las ocho tablas contiene datos, se omite.
-- No se crean tablas de control ni se reinician saldos al repetir la carga.
USE eurekabank_db;
SET NAMES utf8mb4;
START TRANSACTION;
SET @cargar_demo = NOT EXISTS(SELECT 1 FROM clientes)
 AND NOT EXISTS(SELECT 1 FROM usuarios) AND NOT EXISTS(SELECT 1 FROM cuentas)
 AND NOT EXISTS(SELECT 1 FROM movimientos) AND NOT EXISTS(SELECT 1 FROM establecimientos)
 AND NOT EXISTS(SELECT 1 FROM codigos_qr) AND NOT EXISTS(SELECT 1 FROM pagos)
 AND NOT EXISTS(SELECT 1 FROM agencias);

INSERT INTO clientes (id_cliente, identificacion, nombre, apellido, correo, telefono, fecha_registro)
SELECT * FROM (
  SELECT 1 AS c0, 'DEMO-ADMIN' AS c1, 'MONSTER' AS c2, 'ADMINISTRADOR' AS c3, 'monster@eurekabank.example' AS c4, '0990000000' AS c5, '2026-11-25 09:00:00' AS c6
  UNION ALL SELECT 2, 'DEMO-CAJERO', 'ANA', 'CAJERA DEMO', 'cajero1@eurekabank.example', '0990000000', '2026-11-25 09:00:00'
  UNION ALL SELECT 3, '1712345678', 'MATIAS SEBASTIAN', 'TORRES VILLACIS', 'cliente1@eurekabank.example', '0990000000', '2026-11-25 09:00:00'
  UNION ALL SELECT 4, '1723456789', 'VALENTINA SOFIA', 'RAMIREZ LEON', 'cliente2@eurekabank.example', '0990000000', '2026-11-25 09:00:00'
  UNION ALL SELECT 5, '1799999999001', 'MERCADO DEMO', 'PICHINCHA', 'comercio1@eurekabank.example', '0990000000', '2026-11-25 09:00:00'
  UNION ALL SELECT 6, '1799999998001', 'CAFETERIA DEMO', 'CUMBAYA', 'comercio2@eurekabank.example', '0990000000', '2026-11-25 09:00:00'
) AS demo WHERE @cargar_demo;

INSERT INTO usuarios (id_usuario, id_cliente, username, password_hash, rol, activo)
SELECT * FROM (
  SELECT 1 AS c0, 1 AS c1, 'MONSTER' AS c2, '$2a$12$xc1HSgCggADgZZUQ13FuiOZbIA8NBBXzlSKwXJ.qGsGDRgg94B88y' AS c3, 'ADMIN' AS c4, 1 AS c5
  UNION ALL SELECT 2, 2, 'CAJERO1', '$2a$12$mlckXZwq6/jx.9FsoXrlUee89p10yAzZWjnGMzZWVMG4j.Xf/1b/K', 'CAJERO', 1
  UNION ALL SELECT 3, 3, 'CLIENTE1', '$2a$12$neQMcIZTwcnH3wH/FvsK9ewGpbR9NzMQpz5v9snXxtkOBI96xUkKS', 'CLIENTE', 1
  UNION ALL SELECT 4, 4, 'CLIENTE2', '$2a$12$R/SBlr.2BA8VMv598P2XUO.0C2H6bVDQN9fW111kfqCO55vOnu8Sy', 'CLIENTE', 1
  UNION ALL SELECT 5, 5, 'COMERCIO1', '$2a$12$P29kU299PQEx9OgXcOlvNezwJ2/dGgs1DuKZASkixrUsXSOAUKdqG', 'CLIENTE', 1
  UNION ALL SELECT 6, 6, 'COMERCIO2', '$2a$12$d/UJTHpNBAiPcqgpwmjaguNwEUya6tuJLt8oEXgQTDztwKy.zS42O', 'CLIENTE', 1
) AS demo WHERE @cargar_demo;

INSERT INTO cuentas (id_cuenta, id_cliente, numero_cuenta, tipo, saldo, moneda, estado)
SELECT * FROM (
  SELECT 1 AS c0, 3 AS c1, '1000000001' AS c2, 'AHORROS' AS c3, 454.5 AS c4, 'USD' AS c5, 'ACTIVA' AS c6
  UNION ALL SELECT 2, 4, '1000000002', 'AHORROS', 2480.3, 'USD', 'ACTIVA'
  UNION ALL SELECT 3, 3, '1000000003', 'CORRIENTE', 5000.0, 'USD', 'ACTIVA'
  UNION ALL SELECT 4, 5, '1000000004', 'COMERCIAL', 1045.5, 'USD', 'ACTIVA'
  UNION ALL SELECT 5, 6, '1000000005', 'COMERCIAL', 300.0, 'USD', 'ACTIVA'
  UNION ALL SELECT 6, 3, '1000000006', 'AHORROS', 25.0, 'USD', 'INACTIVA'
) AS demo WHERE @cargar_demo;

INSERT INTO establecimientos (id_establecimiento, nombre, ruc, direccion, telefono, correo, id_cuenta_receptora, estado, fecha_registro)
SELECT * FROM (
  SELECT 1 AS c0, 'Mercado Demo Pichincha' AS c1, '1799999999001' AS c2, 'Quito - sector de prueba' AS c3, '020000000' AS c4, 'mercado@eurekabank.example' AS c5, 4 AS c6, 'ACTIVO' AS c7, '2026-11-25 09:00:00' AS c8
  UNION ALL SELECT 2, 'Cafeteria Demo Cumbaya', '1799999998001', 'Cumbaya - sector de prueba', '020000000', 'cafe@eurekabank.example', 5, 'INACTIVO', '2026-11-25 09:00:00'
) AS demo WHERE @cargar_demo;

INSERT INTO codigos_qr (id_qr, id_establecimiento, token, estado, fecha_creacion, fecha_expiracion)
SELECT * FROM (
  SELECT 1 AS c0, 1 AS c1, 'ba63ecb3-05b2-533a-93d5-eb886e577b22' AS c2, 'ACTIVO' AS c3, '2026-01-01 09:00:00' AS c4, '2099-12-31 23:59:59' AS c5
  UNION ALL SELECT 2, 1, 'ebc9d300-c62b-5633-a6bc-a6f38c44af03', 'ACTIVO', '2020-01-01 09:00:00', '2020-01-02 09:00:00'
  UNION ALL SELECT 3, 1, '0cb5532b-3289-58e5-9ab4-117ce16a1b8b', 'INACTIVO', '2026-01-01 09:00:00', NULL
  UNION ALL SELECT 4, 2, '5f60a0fd-c580-5243-a538-a7c6f35ce516', 'ACTIVO', '2026-01-01 09:00:00', NULL
) AS demo WHERE @cargar_demo;

INSERT INTO pagos (id_pago, referencia, id_cliente, id_cuenta_origen, id_establecimiento, id_qr, importe, moneda, estado, clave_idempotencia, fecha_pago, fecha_creacion)
SELECT * FROM (
  SELECT 1 AS c0, 'DEMO-PAGO-0001' AS c1, 3 AS c2, 1 AS c3, 1 AS c4, 1 AS c5, 45.5 AS c6, 'USD' AS c7, 'CONFIRMADO' AS c8, 'DEMO-local-pago-0001' AS c9, '2026-11-25 10:00:00' AS c10, '2026-11-25 10:00:00' AS c11
) AS demo WHERE @cargar_demo;

INSERT INTO movimientos (id_movimiento, id_cuenta, tipo, valor, fecha, descripcion, saldo_resultante)
SELECT * FROM (
  SELECT 1 AS c0, 1 AS c1, 'DEPOSITO' AS c2, 500.0 AS c3, '2026-11-25 09:00:00' AS c4, 'Apertura de prueba' AS c5, 500.0 AS c6
  UNION ALL SELECT 2, 2, 'DEPOSITO', 2480.3, '2026-11-25 09:00:00', 'Apertura de prueba', 2480.3
  UNION ALL SELECT 3, 3, 'DEPOSITO', 5000.0, '2026-11-25 09:00:00', 'Apertura de prueba', 5000.0
  UNION ALL SELECT 4, 4, 'DEPOSITO', 1000.0, '2026-11-25 09:00:00', 'Apertura de prueba', 1000.0
  UNION ALL SELECT 5, 5, 'DEPOSITO', 300.0, '2026-11-25 09:00:00', 'Apertura de prueba', 300.0
  UNION ALL SELECT 6, 6, 'DEPOSITO', 25.0, '2026-11-25 09:00:00', 'Apertura de prueba', 25.0
  UNION ALL SELECT 7, 1, 'PAGO_QR_SALIDA', 45.5, '2026-11-25 10:00:00', 'Pago QR DEMO-PAGO-0001', 454.5
  UNION ALL SELECT 8, 4, 'PAGO_QR_ENTRADA', 45.5, '2026-11-25 10:00:00', 'Cobro QR DEMO-PAGO-0001', 1045.5
) AS demo WHERE @cargar_demo;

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
) AS demo WHERE @cargar_demo;

COMMIT;
