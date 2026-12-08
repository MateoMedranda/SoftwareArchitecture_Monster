# Servidor SOAP de EurekaBank

El proyecto Java está en `EUREKABANK`. Ábrelo en NetBeans, compílalo y despliega `EUREKABANK-SOAP` en Payara.

SOAP y RESTful usan la misma base MySQL. Su preparación está centralizada en `TG.2.3. PAO202651_EUREKABANK_RESTFUL_JAVA_NRC36884_GR07/03. BDD`:

- `Manual`: ejecuta el SQL completo con MySQL Workbench.
- `Docker`: ejecuta `docker compose up -d --wait` desde esa carpeta.

Lee el README de la opción que vayas a usar. No necesitas crear otra base para SOAP.

`.development.env` se mantiene en SERVIDOR porque contiene la conexión que utiliza Java. En Windows, la base es `eurekabank_db` en `127.0.0.1:3308`; dentro de Payara Docker se usa `host.docker.internal:3308`. Configura `ENV_FILE` en Payara con el archivo adecuado.
