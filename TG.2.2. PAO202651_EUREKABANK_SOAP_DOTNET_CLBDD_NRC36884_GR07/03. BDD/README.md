# Base local SQL Server

SOAP y REST usan el mismo contenedor `eurekabank_sqlserver`, puerto `1433`, base `arquitectura_db`. Prepara la base una sola vez para ambos proyectos.

## Ejecutar manualmente

Abre `Manual/01-inicializar.sql` en SQL Server Management Studio y ejecútalo completo con permisos para crear/ampliar la base. Crea tablas, índices y datos iniciales que falten. Si la base ya existe, conserva cuentas, contraseñas y saldos. Puedes volver a ejecutarlo. El nombre de la base se cambia en las primeras líneas si necesitas otro.

## Docker

Entra en `Docker`. El `.env` local contiene la clave SA del contenedor y el puerto. En otra máquina copia `.env.example` como `.env` y define una clave fuerte antes de iniciar.

Si **ya existe** el contenedor local, no crees otro ni borres su volumen:

```powershell
docker start eurekabank_sqlserver
docker cp ./01-inicializar.sql eurekabank_sqlserver:/tmp/eurekabank-inicializar.sql
docker exec eurekabank_sqlserver sh -c '/opt/mssql-tools18/bin/sqlcmd -C -S localhost -U sa -P "$MSSQL_SA_PASSWORD" -i /tmp/eurekabank-inicializar.sql -b'
```

Si es una instalación nueva y no existe ese contenedor:

```powershell
docker compose up -d
```

Compose inicia SQL Server, espera a que responda y ejecuta el mismo script. Usa el volumen persistente `04servidor_sqlserver_data`. El servicio `init` debe terminar con código 0; revisa con `docker compose logs init`. No ejecutes a la vez los Compose de SOAP y REST, son la misma base.

En los `.development.env` de los servidores usa `127.0.0.1`, puerto `1433`, base `arquitectura_db` y la misma clave. No es MySQL. El cambio futuro a nube se hace en la conexión del servidor, como explica el README principal.

Los datos y ubicaciones iniciales son ejemplos del taller. Los QR se generan desde la aplicación; no hay códigos reutilizables ni pagos precreados.
