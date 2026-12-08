# Servidor RESTful de EurekaBank

El proyecto Java está en `EUREKABANK`. Ábrelo en NetBeans, compílalo y despliega `EUREKABANK-RESTFUL` en Payara.

## Base de datos

Los archivos para crear y cargar MySQL están únicamente en `../03. BDD`:

- `Manual`: abre y ejecuta el SQL completo con MySQL Workbench.
- `Docker`: abre una terminal en esa carpeta y ejecuta `docker compose up -d --wait`.

Cada opción tiene un README corto. Ambas crean la misma base y los mismos datos iniciales. El SQL manual borra la base antes de cargarla; úsalo solo para empezar desde cero.

## Conexión del servidor

`.development.env` se conserva aquí porque Java lo necesita para conectarse a MySQL y configurar sus sesiones. No crea tablas ni carga datos.

Desde Windows, MySQL usa `127.0.0.1:3308`, base `eurekabank_db` y usuario `MONSTER`. Si Payara está dentro de Docker, usa `host.docker.internal:3308` para alcanzar ese MySQL.

Configura `ENV_FILE` en Payara con la ruta del archivo que corresponda al entorno. No copies contraseñas al código fuente.

`verificar-configuracion.ps1` comprueba que la conexión de Java coincida con `../03. BDD/Docker/.env`, sin mostrar contraseñas. Los scripts de prueba del servicio trabajan contra la API; la preparación de la base se hace desde BDD.

El servidor SOAP y el RESTful comparten la misma base de datos.
