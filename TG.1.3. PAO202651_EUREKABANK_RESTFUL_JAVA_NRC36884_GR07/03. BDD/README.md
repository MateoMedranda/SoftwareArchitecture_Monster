La base local sigue el DDL del TALLER MASHUP EUREKABANK JAVA_MySQL: exactamente ocho tablas, 68 columnas y nueve claves foraneas. El detalle de las diferencias corregidas esta en ALINEACION_TALLER.md.

| Tabla | Columnas |
|---|---:|
| clientes | 7 |
| usuarios | 6 |
| cuentas | 7 |
| movimientos | 7 |
| establecimientos | 9 |
| codigos_qr | 6 |
| pagos | 12 |
| agencias | 14 |

El esquema canonico es EUREKABANK_MASHUP.sql. EUREKABANK_MYSQL.sql y ../04. SERVIDOR/01-modelo.sql son copias identicas. Los datos estan en DATOS_PRUEBA_MASHUP.sql y ../04. SERVIDOR/02-datos.sql. El manifiesto especificacion_taller.json es un archivo de comprobacion, no una tabla.

Desde la raiz del proyecto, en PowerShell:

```powershell
& '.\04. SERVIDOR\iniciar-bdd.ps1'
```

Docker Desktop debe estar iniciado. El script espera que MySQL este saludable y ejecuta verificar-bdd.ps1, que delega en verificar-taller.ps1. Las 31 verificaciones comprueban estructura y datos iniciales; los cambios monetarios de prueba se revierten con rollback.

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

Las credenciales son exclusivas de desarrollo. MONSTER puede consultar y modificar datos, pero no alterar el esquema. MYSQL_ROOT_PASSWORD, MYSQL_APP_PASSWORD y MYSQL_LOCAL_PORT permiten configurar Compose.

Los scripts init se ejecutan solamente con un volumen vacio. Iniciar o reiniciar conserva saldos y registros. Repetir el archivo de datos no modifica una base que ya tiene registros; no se usa una tabla de control. CREATE IF NOT EXISTS no migra versiones anteriores.

| Usuario de aplicacion | Contrasena demo | Rol |
|---|---|---|
| MONSTER | MONSTER9 | ADMIN |
| CAJERO1 | Cajero1*2026 | CAJERO |
| CLIENTE1 | Cliente1*2026 | CLIENTE |
| CLIENTE2 | Cliente2*2026 | CLIENTE |
| COMERCIO1 | Comercio1*2026 | CLIENTE |
| COMERCIO2 | Comercio2*2026 | CLIENTE |

Se generaron y verificaron hashes BCrypt validos para estas claves. El usuario de acceso a MySQL es distinto de los usuarios almacenados en usuarios.

| Cuenta | Titular | Saldo USD | Estado |
|---|---|---:|---|
| 1000000001 | CLIENTE1 | 454.50 | ACTIVA |
| 1000000002 | CLIENTE2 | 2480.30 | ACTIVA |
| 1000000003 | CLIENTE1 | 5000.00 | ACTIVA |
| 1000000004 | COMERCIO1 | 1045.50 | ACTIVA |
| 1000000005 | COMERCIO2 | 300.00 | ACTIVA |
| 1000000006 | CLIENTE1 | 25.00 | INACTIVA |

El taller asigna un titular por cuenta mediante id_cliente; no hay cuentas compartidas ni tabla PERTENECE. El pago DEMO-PAGO-0001 por 45.50 reduce el saldo inicial del cliente de 500.00 a 454.50 y aumenta el del comercio de 1000.00 a 1045.50. Existen seis movimientos de apertura y dos del pago. El total de saldos USD es 9305.30.

Hay nueve agencias ficticias con coordenadas aproximadas en Pichincha: Quito La Carolina, Quito Centro, Cumbaya, Tumbaco, Sangolqui, Machachi, Cayambe, San Miguel de los Bancos y Pedro Vicente Maldonado. La ultima esta inactiva para comprobar el filtrado. No son oficinas bancarias reales ni direcciones comerciales verificadas.

```sql
SELECT * FROM agencias WHERE estado='ACTIVA' ORDER BY codigo;
```

Se mantienen establecimientos, codigos_qr y pagos. Hay QR vigente, expirado, inactivo y de comercio inactivo. CONSULTAS_VERIFICACION.sql muestra el contenido EUREKABANK|PAY|<token>. Los movimientos usan su descripcion para identificar la referencia del pago, sin agregar un campo no documentado.

La conversion monetaria se obtendra del servicio externo. No se creo una tabla TASA_CAMBIO ni se cargaron tasas ficticias. Tampoco hay tablas TOKEN, ROL, SUCURSAL, CONTROL_CARGA ni vistas adicionales.

El servicio Java futuro debe validar titularidad, estado, expiracion, moneda, saldo y maximo dos decimales, y confirmar pago, movimientos y saldos en una transaccion. El esquema conserva exactamente las restricciones del DDL del taller, sin sustituir esas validaciones de servicio por estructuras adicionales.

El Java anterior requiere adaptacion: actualmente utiliza nombres de tablas anteriores, UUID y SHA-256, mientras el taller utiliza nombres en plural, BIGINT y BCrypt. La configuracion local ../04. SERVIDOR/.development.env apunta a eurekabank_db, pero no se ha reconfigurado Payara ni adaptado sus DAO. No se agregaron vistas de compatibilidad.

```powershell
& '.\04. SERVIDOR\verificar-bdd.ps1'
docker compose -f '.\04. SERVIDOR\docker-compose.yml' ps
docker compose -f '.\04. SERVIDOR\docker-compose.yml' logs --tail 60 mysql
docker compose -f '.\04. SERVIDOR\docker-compose.yml' stop
```

El volumen anterior eurekabank_rest_mysql_data y el respaldo SQL respaldos/pre_alineacion_taller.sql se conservaron. El proyecto SOAP y AWS permanecen sin cambios. No ejecutar scripts del directorio respaldos sobre la base nueva.

El MER vigente esta en ../02. MER/MER_EUREKABANK_MASHUP.html y en los modelos PowerDesigner cuyo nombre incluye TALLER. Abrir ../02. MER/01_MER.prj para acceder a esos modelos. La vista HTML funciona sin servidor ni Internet.
