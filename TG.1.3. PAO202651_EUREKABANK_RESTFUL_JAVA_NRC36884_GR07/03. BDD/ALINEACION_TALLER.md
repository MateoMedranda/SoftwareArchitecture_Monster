La base activa `eurekabank_db` fue reconstruida utilizando exclusivamente los CREATE TABLE de la parte practica del documento `TALLER MASHUP EUREKABANK JAVA_MySQL.docx`. La excepcion solicitada para QR se conserva mediante `establecimientos`, `codigos_qr` y `pagos`, que tambien estan especificadas en la ampliacion del taller.

| Tabla del taller | Columnas | Clave primaria | Relacion documentada |
|---|---:|---|---|
| clientes | 7 | id_cliente BIGINT AUTO_INCREMENT | Datos del cliente |
| usuarios | 6 | id_usuario BIGINT AUTO_INCREMENT | id_cliente unico referencia clientes |
| cuentas | 7 | id_cuenta BIGINT AUTO_INCREMENT | id_cliente referencia clientes |
| movimientos | 7 | id_movimiento BIGINT AUTO_INCREMENT | id_cuenta referencia cuentas |
| establecimientos | 9 | id_establecimiento BIGINT AUTO_INCREMENT | Cuenta receptora unica referencia cuentas |
| codigos_qr | 6 | id_qr BIGINT AUTO_INCREMENT | id_establecimiento referencia establecimientos |
| pagos | 12 | id_pago BIGINT AUTO_INCREMENT | Cliente, cuenta origen, establecimiento y QR |
| agencias | 14 | id_agencia BIGINT AUTO_INCREMENT | Independiente, como en el documento |
| Total | 68 | 8 claves primarias | 9 claves foraneas |

Se eliminaron del esquema activo los siguientes elementos de la version anterior:

| Elemento anterior | Motivo |
|---|---|
| ROL | El taller define rol como columna de usuarios |
| TOKEN | El DDL del taller no define esta tabla |
| PERTENECE | El titular se relaciona directamente mediante cuentas.id_cliente |
| SUCURSAL | El taller define agencias como tabla independiente |
| AGENCIA y vista AGENCIAS | Se sustituyen por la unica tabla agencias documentada |
| TASA_CAMBIO | Se menciona el concepto y se recomienda cache, pero no se define esa tabla; no se persiste |
| CONTROL_CARGA | Era una tabla tecnica agregada, ausente del taller |
| Campos extra de auditoria, canton, pago en movimientos y destino en pagos | No forman parte de los CREATE TABLE del documento |
| Restricciones adicionales de la version previa | Se conservaron las PK, UNIQUE, FK, CHECK e indice explicitos del taller |

Tambien se separaron clientes de usuarios, se utilizaron los identificadores BIGINT AUTO_INCREMENT y se recuperaron los nombres, tipos, longitudes, nulabilidad y valores predeterminados del documento. Por ejemplo, numero_cuenta admite VARCHAR(30), movimientos utiliza fecha/descripcion/saldo_resultante, y agencias.estado utiliza el ENUM ACTIVA/INACTIVA.

El DDL se mantiene en `EUREKABANK_MASHUP.sql` y sus dos copias identicas `EUREKABANK_MYSQL.sql` y `../04. SERVIDOR/01-modelo.sql`. `especificacion_taller.json` es un archivo de verificacion; no se carga como tabla ni crea objetos en MySQL. `tools/alinear_taller.py` extrae las ocho definiciones del contenido del DOCX conservado para la revision.

La verificacion en Docker paso 31 comprobaciones. Se contrastaron las 68 columnas con el manifiesto en tipo, nulabilidad, DEFAULT y AUTO_INCREMENT; las ocho PK, todas las claves UNIQUE, las nueve FK, el CHECK de importe positivo y el indice de estado de agencias. No hay vistas, tablas de control, triggers, rutinas ni eventos adicionales en la base activa.

El servidor MySQL crea automaticamente los indices de soporte necesarios para las claves foraneas; estos son consecuencia de las relaciones del DDL y no agregan tablas ni campos al modelo.

Las otras comprobaciones verificaron datos geograficos de Pichincha, hashes BCrypt, saldos, registros QR, idempotencia, permisos y rollback. Los datos son ficticios. Las pruebas de validacion de titularidad, estado, expiracion y monedas que el taller asigna al servicio Java no se presentan como restricciones adicionales de base de datos.

El volumen anterior `eurekabank_rest_mysql_data` fue conservado y su respaldo SQL esta en `respaldos/pre_alineacion_taller.sql`. El volumen activo es `eurekabank_rest_mysql_taller_data`; no contiene la base anterior `arquitectura_db`. No se modifico AWS.

El proyecto PowerDesigner `../02. MER/01_MER.prj` referencia los nuevos modelos con nombre TALLER. El archivo fisico anterior estaba abierto y bloqueado en PowerDesigner, por lo que no se sobrescribio. Los modelos TALLER y la vista HTML/SVG/PNG representan las ocho tablas actuales.

Esta alineacion cambia el contrato del Java anterior: sus DAO usan tablas como USUARIO/CUENTA/TRANSACCION, UUID y SHA-256. La base del taller usa usuarios/cuentas/movimientos, BIGINT y hashes BCrypt. El Java requiere una adaptacion posterior antes de conectarlo a esta base; no se agregaron vistas de compatibilidad porque no estan definidas en el taller.
