# API REST de EUREKABANK

Base URL: `http://localhost:8080/EUREKABANK-RESTFUL/api`. Las respuestas son JSON y las rutas protegidas reciben `Authorization: Bearer <JWT>`.

## Endpoints existentes

- `POST /auth/login`, `POST /auth/logout`, `GET /auth/verificar`
- CRUD y perfil de usuarios: `/usuarios`, `/usuarios/{id}/perfil`
- CRUD de cuentas: `/cuentas`; creacion/asignacion: `POST /cuentas/para-usuario/{usuarioId}`
- Disponibilidad y long polling: `/cuentas/{id}/disponibilidad`
- Movimientos, transferencias y reversas: `/transacciones`
- Asignaciones cuenta/usuario: `/asignaciones`
- Conversión con Frankfurter: `POST /conversion`

## Pagos QR

- `POST /qr/establecimientos`: registra un comercio (ADMIN).
- `GET /qr/establecimientos`: lista comercios (ADMIN).
- `POST /qr/establecimientos/{id}/codigos?diasVigencia=30`: genera un QR (ADMIN).
- `GET /qr/establecimientos/{id}/codigos`: lista los QR del comercio (ADMIN).
- `GET /qr/imagen/{id}`: devuelve el PNG del QR (ADMIN).
- `GET /qr/validar/{token}`: valida un QR y muestra solo datos publicos del comercio (cualquier usuario autenticado).
- `POST /qr/pagos`: paga un QR; debita al cliente y acredita al comercio en una sola transaccion JDBC.
- `GET /qr/pagos`: historial del usuario o de todos los pagos si es ADMIN.
- `GET /qr/pagos/{id}`: consulta un pago del titular o ADMIN.
- `POST /qr/pagos/{id}/anular`: anula un pago confirmado (ADMIN) y genera los movimientos de reversa.

El contenido del QR es `EUREKABANK|PAY|<token>`. La validacion acepta el token puro o el contenido completo. El pago exige `token`, `cuentaOrigenId`, `importe` y `claveIdempotencia`; el importe debe ser positivo y tener como maximo dos decimales.

## Prueba rapida: crear y comprobar un QR

Con Payara y MySQL iniciados:

```powershell
& '.\probar-flujo-qr.ps1'
```

El script inicia sesion como `MONSTER`, toma un establecimiento activo, crea un QR con 30 dias de vigencia, lo valida con `GET /qr/validar/{token}` y descarga la imagen PNG en la carpeta del script. Para usar otro establecimiento:

```powershell
& '.\probar-flujo-qr.ps1' -EstablecimientoId '11111111-1111-4111-8111-111111111111'
```

## Base de datos local

MySQL se publica en `127.0.0.1:3308`, base `eurekabank_db`, usuario `MONSTER` y contrasena local `MONSTER9`. El contenedor es `eurekabank_rest_mysql`.

El esquema local conserva las tablas del servidor Java (`ROL`, `SUCURSAL`, `USUARIO`, `CUENTA`, `PERTENECE`, `TOKEN`, `TRANSACCION`) y agrega las tablas QR `ESTABLECIMIENTO`, `CODIGO_QR` y `PAGO`. Son 10 tablas InnoDB con identificadores UUID.

```powershell
# Regenerar desde cero (borra los datos locales del volumen)
docker compose -f '.\docker-compose.yml' down -v
docker compose -f '.\docker-compose.yml' up -d --wait

# Verificar estructura, datos y restricciones
& '.\verificar-bdd.ps1'
```

`verificar-bdd.ps1` delega en `verificar-taller.ps1` y ejecuta 20 comprobaciones. Los cambios monetarios de prueba se revierten con rollback.

| Usuario | Contrasena | Rol |
|---|---|---|
| MONSTER | MONSTER9 | ADMIN |
| CAJERO1 | Cajero1*2026 | CAJERO |
| CLIENTE1 | Cliente1*2026 | CLIENTE |
| CLIENTE2 | Cliente2*2026 | CLIENTE |
| COMERCIO1 | Comercio1*2026 | CLIENTE |

| Cuenta | Titular | Saldo USD | Estado |
|---|---|---:|---|
| 1000000001 | CLIENTE1 | 454.50 | ACTIVA |
| 1000000002 | CLIENTE2 | 2480.30 | ACTIVA |
| 1000000003 | CLIENTE1 | 5000.00 | ACTIVA |
| 1000000004 | COMERCIO1 | 1045.50 | ACTIVA |
| 1000000006 | CLIENTE1 | 25.00 | INACTIVA |

Datos QR de prueba:

- Establecimiento: `Supermercado Demo Pichincha`, RUC `1799999999001`.
- QR activo: `ba63ecb3-05b2-533a-93d5-eb886e577b22`.
- Cuenta receptora del comercio: `1000000004`.
- Pago confirmado de ejemplo: `DEMO-PAGO-0001` por USD 45.50.

La configuracion de Payara debe apuntar al puerto `3308`. Copie `EUREKABANK/.development.env.example` a `EUREKABANK/.development.env` y ajuste `ENV_FILE` si el archivo queda fuera del directorio de trabajo del servidor.

Si Payara se ejecuta en Docker y MySQL se publica en el host, use `MYSQL_HOST=host.docker.internal` y `MYSQL_PUERTO=3308`. Si Payara se ejecuta directamente en Windows, use `MYSQL_HOST=127.0.0.1`. Copie el archivo dentro del contenedor, por ejemplo en `/opt/payara/.development.env`, antes de desplegar el WAR.

La guia de datos y consultas esta en [`../03. BDD/README.md`](../03.%20BDD/README.md).

## Conversión con Frankfurter

`POST /api/conversion` requiere `Authorization: Bearer <JWT>` y recibe JSON:

```json
{"importe": 2500.00, "origen": "USD", "destino": "EUR"}
```

La respuesta contiene `importe`, `origen`, `destino`, `tasa`, `resultado` y `fecha`. La tasa y su fecha se consultan a Frankfurter v2; no se persisten datos ni se modifican saldos.

## OpenAPI y Swagger UI

Despues de desplegar el WAR, abra `http://localhost:8080/EUREKABANK-RESTFUL/swagger-ui.html`. La especificacion esta en `src/main/webapp/openapi.yaml` y se sirve como `http://localhost:8080/EUREKABANK-RESTFUL/openapi.yaml`.
