/*==============================================================*/
/* EUREKABANK - 02. DATOS INICIALES (SERVIDOR REST + QR)        */
/* Requiere haber ejecutado 01-modelo.sql                       */
/* Motor: MySQL 8.0 (contenedor local)                          */
/*==============================================================*/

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
