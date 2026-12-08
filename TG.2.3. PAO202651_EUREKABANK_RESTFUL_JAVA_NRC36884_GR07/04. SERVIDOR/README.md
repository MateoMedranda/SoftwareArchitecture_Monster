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
- Agencias y rutas: `GET /agencias` (catalogo publico de agencias activas).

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

Configuraciones: `.env` proporciona las variables de Compose; `.development.env` configura el servidor ejecutado en Windows. Dentro de Payara Docker, usar un perfil externo con `MYSQL_HOST=host.docker.internal`, `MYSQL_PUERTO=3308` y `EUREKABANK_URL=http://127.0.0.1:8080/EUREKABANK-RESTFUL/api`, indicado mediante `ENV_FILE`. El perfil local de Windows usa `127.0.0.1` para MySQL y `9080` para acceder a la API publicada. `verificar-configuracion.ps1` comprueba claves, duplicados y consistencia sin imprimir contrasenas ni el secreto JWT.

MySQL se publica en `127.0.0.1:3308`, base `eurekabank_db`, usuario `MONSTER` y contrasena local `MONSTER9`. El contenedor es `eurekabank_rest_mysql`.

El esquema local conserva las diez tablas bancarias y QR del servidor Java y agrega `agencias` mediante `04-agencias.sql`. Son once tablas InnoDB: las diez originales usan UUID y `agencias` conserva el identificador numerico del taller. La extension es aditiva e idempotente.

```powershell
# Iniciar la base integrada sin borrar los volumenes anteriores
docker compose -f '.\docker-compose.yml' up -d --wait

# Verificar estructura, datos y restricciones
& '.\verificar-bdd.ps1'
```

`verificar-bdd.ps1` delega en `verificar-taller.ps1` y ejecuta 21 comprobaciones. Los cambios monetarios de prueba se revierten con rollback.

El volumen integrado se llama `eurekabank_rest_mysql_integrado_data`. Se conservan los volumenes anteriores, incluido `eurekabank_rest_mysql_taller_data` del esquema previo y MySQL 8.4; no se intenta abrirlos con MySQL 8.0. Los scripts de inicializacion bancaria se usan solo en un volumen nuevo. Para agregar agencias a una base bancaria existente, ejecutar exclusivamente `04-agencias.sql`, sin repetir `01-modelo.sql`.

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

La configuracion de Payara debe apuntar al puerto `3308`. Use el archivo `.development.env.example` de la raiz como referencia para `04. SERVIDOR/.development.env` y configure `ENV_FILE` con su ruta. El WAR excluye `.development.env` para evitar que una configuracion empaquetada apunte a otro servidor o base de datos.

Si Payara se ejecuta en Docker y MySQL se publica en el host, use `MYSQL_HOST=host.docker.internal` y `MYSQL_PUERTO=3308`. Si Payara se ejecuta directamente en Windows, use `MYSQL_HOST=127.0.0.1`. Copie el archivo dentro del contenedor, por ejemplo en `/opt/payara/.development.env`, antes de desplegar el WAR.

En el entorno Docker verificado, la interfaz publica es `http://localhost:9080/EUREKABANK_CLIWEB_RESTFUL/login.xhtml`. El cliente dentro de ese mismo Payara consulta `http://127.0.0.1:8080/EUREKABANK-RESTFUL/api`; `9080` es el puerto publicado en Windows. Para un cliente desplegado en otra JVM, configurar `EUREKABANK_URL` como variable de entorno o propiedad JVM con la URL que esa JVM puede alcanzar. Se aceptan host, contexto y URL completa terminada en `/api` sin duplicar el contexto.

La guia de datos y consultas esta en [`../03. BDD/README.md`](../03.%20BDD/README.md).

## Conversión con Frankfurter

`POST /api/conversion` requiere `Authorization: Bearer <JWT>` y recibe JSON:

```json
{"importe": 2500.00, "origen": "USD", "destino": "EUR"}
```

La respuesta contiene `importe`, `origen`, `destino`, `tasa`, `resultado` y `fecha`. La tasa y su fecha se consultan a Frankfurter v2; no se persisten datos ni se modifican saldos.

## OpenAPI y Swagger UI

Despues de desplegar el WAR, abra `http://localhost:8080/EUREKABANK-RESTFUL/swagger-ui.html`. La especificacion esta en `src/main/webapp/openapi.yaml` y se sirve como `http://localhost:8080/EUREKABANK-RESTFUL/openapi.yaml`.
