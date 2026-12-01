# Base de datos local de EUREKABANK

La base local del servidor REST usa el esquema Java en mayusculas y agrega las tablas necesarias para pagos QR. Son 10 tablas InnoDB, con identificadores UUID y `utf8mb4_unicode_ci`.

| Tabla | Proposito |
|---|---|
| `ROL` | Roles ADMIN, CAJERO y CLIENTE |
| `SUCURSAL` | Sucursales bancarias |
| `USUARIO` | Usuarios y contrasenas SHA-256 |
| `CUENTA` | Cuentas y saldos en USD |
| `PERTENECE` | Titularidad de cuentas |
| `TOKEN` | Tokens JWT emitidos |
| `TRANSACCION` | Movimientos auditables |
| `ESTABLECIMIENTO` | Comercios y su cuenta receptora |
| `CODIGO_QR` | Codigos QR emitidos por comercio |
| `PAGO` | Pagos QR confirmados o anulados |

El modelo esta en `../04. SERVIDOR/01-modelo.sql`, los datos en `../04. SERVIDOR/02-datos.sql` y los permisos locales en `../04. SERVIDOR/03-permisos.sql`.

## Inicio y regeneracion

Desde la raiz del proyecto, en PowerShell:

```powershell
& '.\04. SERVIDOR\iniciar-bdd.ps1'
```

Para regenerar la base desde cero:

```powershell
docker compose -f '.\04. SERVIDOR\docker-compose.yml' down -v
docker compose -f '.\04. SERVIDOR\docker-compose.yml' up -d --wait
& '.\04. SERVIDOR\verificar-bdd.ps1'
```

Docker Desktop debe estar iniciado. El script espera que MySQL este saludable y ejecuta `verificar-bdd.ps1`, que delega en `verificar-taller.ps1`. Las 20 comprobaciones revisan estructura, relaciones, datos iniciales, permisos y restricciones; los cambios monetarios de prueba se revierten con rollback.

| Conexion local | Valor |
|---|---|
| Host | 127.0.0.1 |
| Puerto | 3308 |
| Base | eurekabank_db |
| Usuario MySQL de aplicacion | MONSTER |
| Contrasena local de aplicacion | MONSTER9 |
| Administrador MySQL | root / admin |
| Contenedor | eurekabank_rest_mysql |
| Volumen activo | eurekabank_rest_mysql_taller_data |

Las credenciales son exclusivas de desarrollo. `MONSTER` puede consultar y modificar datos, pero no alterar el esquema. `MYSQL_ROOT_PASSWORD`, `MYSQL_APP_PASSWORD` y `MYSQL_LOCAL_PORT` permiten configurar Compose.

Los scripts init se ejecutan solamente con un volumen vacio. Iniciar o reiniciar conserva saldos y registros. `CREATE IF NOT EXISTS` no migra versiones anteriores: para cambiar el esquema hay que regenerar el volumen.

## Usuarios demo

| Usuario | Contrasena demo | Rol |
|---|---|---|
| MONSTER | MONSTER9 | ADMIN |
| CAJERO1 | Cajero1*2026 | CAJERO |
| CLIENTE1 | Cliente1*2026 | CLIENTE |
| CLIENTE2 | Cliente2*2026 | CLIENTE |
| COMERCIO1 | Comercio1*2026 | CLIENTE |

Las contrasenas se almacenan como SHA-256, igual que en `LoginServicio`. El usuario de acceso a MySQL es distinto de los usuarios almacenados en `USUARIO`.

| Cuenta | Titular | Saldo USD | Estado |
|---|---|---:|---|
| 1000000001 | CLIENTE1 | 454.50 | ACTIVA |
| 1000000002 | CLIENTE2 | 2480.30 | ACTIVA |
| 1000000003 | CLIENTE1 | 5000.00 | ACTIVA |
| 1000000004 | COMERCIO1 | 1045.50 | ACTIVA |
| 1000000006 | CLIENTE1 | 25.00 | INACTIVA |

## Datos QR

El establecimiento `Supermercado Demo Pichincha` tiene RUC `1799999999001` y usa la cuenta `1000000004` como receptora. Se cargan tres QR: uno vigente, uno expirado y uno inactivo.

| QR | Token | Estado |
|---|---|---|
| Vigente | `ba63ecb3-05b2-533a-93d5-eb886e577b22` | ACTIVO |
| Expirado | `ebc9d300-c62b-5633-a6bc-a6f38c44af03` | ACTIVO con fecha vencida |
| Inactivo | `0cb5532b-3289-58e5-9ab4-117ce16a1b8b` | INACTIVO |

El contenido publico de cada QR es `EUREKABANK|PAY|<token>`.

El pago `DEMO-PAGO-0001` por USD 45.50 reduce el saldo de `1000000001` de 500.00 a 454.50 y aumenta el de `1000000004` de 1000.00 a 1045.50. Sus dos movimientos usan los tipos `PAGO_QR_SALIDA#DEMO-PAGO-0001` y `PAGO_QR_ENTRADA#DEMO-PAGO-0001`.

## Consultas de verificacion

```sql
SELECT * FROM ESTABLECIMIENTO;
SELECT QR_TOKEN, QR_ESTADO, QR_EXPIRA_EN FROM CODIGO_QR ORDER BY QR_CREADO_EN;
SELECT PAGO_REFERENCIA, PAGO_IMPORTE, PAGO_ESTADO FROM PAGO;
SELECT TRANSACCION_TIPO, TRANSACCION_SALDO FROM TRANSACCION
WHERE TRANSACCION_TIPO LIKE '%DEMO-PAGO-0001';
```

El pago QR se confirma en una sola transaccion JDBC: debito, credito, registro de `PAGO` y los dos movimientos de `TRANSACCION`. La clave de idempotencia impide duplicar un pago.

## Comandos utiles

```powershell
& '.\04. SERVIDOR\verificar-bdd.ps1'
docker compose -f '.\04. SERVIDOR\docker-compose.yml' ps
docker compose -f '.\04. SERVIDOR\docker-compose.yml' logs --tail 60 mysql
docker compose -f '.\04. SERVIDOR\docker-compose.yml' stop
```

El volumen anterior `eurekabank_rest_mysql_data` y el respaldo SQL `respaldos/pre_alineacion_taller.sql` se conservaron. No ejecutar scripts del directorio `respaldos` sobre la base nueva.

El MER anterior del taller esta en `../02. MER/MER_EUREKABANK_MASHUP.html`. El esquema activo del servidor es el descrito en esta guia y en `../04. SERVIDOR/01-modelo.sql`.
