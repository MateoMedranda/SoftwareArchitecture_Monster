# Verificacion de configuracion y funcionamiento local

Revision realizada el 2 de diciembre de 2026 sobre el cliente web, servidor REST y MySQL de EurekaBank.

## Configuracion comprobada

- `04. SERVIDOR/.development.env`: perfil Windows con host MySQL `127.0.0.1`, puerto `3308`, base `eurekabank_db`, credenciales configuradas, modo SSL local, limites del pool y secreto JWT de longitud valida.
- `04. SERVIDOR/.env`: variables de Compose coherentes con el puerto y la clave de aplicacion del servidor. JWT consistente entre perfiles.
- Payara Docker: archivo externo `/opt/payara/.development.env`, indicado mediante `ENV_FILE`, con host MySQL `host.docker.internal`, puerto `3308` y API interna `http://127.0.0.1:8080/EUREKABANK-RESTFUL/api`.
- Cliente fuera de Docker: `04. CLIWEB/EUREKABANK_CLIWEB/.development.env` apunta a la API publicada en `http://localhost:9080/EUREKABANK-RESTFUL/api`.
- El cliente lee ahora el archivo externo indicado por `EUREKABANK_CLIENT_ENV_FILE` o `ENV_FILE`, ademas de las opciones de URL por propiedad JVM y variable de entorno.
- Se actualizo la copia antigua de configuracion del servidor que apuntaba a `arquitectura_db`. Maven mantiene esa copia excluida del WAR.
- Los archivos con claves reales estan ignorados por Git. No se imprimieron contrasenas ni el secreto JWT.

La comprobacion del archivo activo en el contenedor confirmo que host, puerto, clave MySQL, secreto JWT y URL interna coinciden con el perfil preparado para Docker. Los contenedores existentes de MySQL y Payara se iniciaron conservando sus volumenes.

## Pruebas realizadas

| Comprobacion | Resultado |
| --- | --- |
| Validador de configuracion | Claves requeridas, duplicados, puertos, URL y secretos consistentes. |
| Pruebas Java del servidor | 3 aprobadas, incluida integracion Hibernate contra MySQL real; ninguna omitida. |
| Pruebas Java del cliente | 6 aprobadas: normalizacion de URL, lectura del archivo externo, prioridades, archivo ausente y transporte HTTP. |
| Pruebas JavaScript de mapas | 10 aprobadas. |
| Estructura y restricciones de MySQL | 21 comprobaciones aprobadas. |
| API protegida | Login correcto, tres cuentas del cliente y perfil recuperado. |
| QR | Codigo de demostracion validado como activo; no se confirmaron pagos. |
| Conversion informativa | USD a USD y USD a EUR respondieron correctamente; se compararon las cuentas antes y despues y no hubo cambios. |
| Agencias | Ocho agencias activas devueltas mediante JPA y REST. |
| Navegador Edge | Login, cuentas, validacion QR, navegacion a agencias, regreso al panel y salida de sesion aprobados. |
| Navegador Edge para mapas | Geolocalizacion concedida/denegada, origen manual, ruta real OSRM, seleccion por duracion/distancia con alternativas controladas, fallo del proveedor y pantalla movil comprobados. |

Las alternativas controladas acreditan la seleccion de rutas en la interfaz; la prueba con OSRM real acredita la integracion con el proveedor. Estas comprobaciones se realizaron en el entorno local, sin certificar otros entornos ni ejecutar transferencias o pagos reales.

## Repetir la comprobacion de archivos

Desde la raiz del proyecto:

```powershell
& '.\04. SERVIDOR\verificar-configuracion.ps1'
docker compose -f '.\03. BDD\Docker\docker-compose.yml' ps
```

Interfaz local: [EurekaBank](http://localhost:9080/EUREKABANK_CLIWEB_RESTFUL/login.xhtml).
