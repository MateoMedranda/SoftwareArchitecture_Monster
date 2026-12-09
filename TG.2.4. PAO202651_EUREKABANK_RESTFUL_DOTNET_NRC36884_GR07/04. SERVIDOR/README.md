# Servidor RESTful .NET

Se ejecuta con .NET 10. Desde la raíz: `dotnet run --project "04. SERVIDOR/EurekaBank.Server" --no-launch-profile`.

Escucha en http://localhost:62558. `/health` devuelve 200 cuando conecta con SQL Server.

La conexión está en `.development.env`, en la raíz del proyecto. `ConnectionStrings__EurekaBank` permite cambiar a SQL Server en la nube sin tocar código. Reinicia el servidor después de cambiarla. Para publicar, indica `EUREKABANK_ENV_FILE` con una ruta accesible al servidor o configura las mismas variables en el servicio/IIS.

Los scripts y Docker Compose de la base están únicamente en `03. BDD`. Consulta el README de la raíz para las cuentas iniciales y las funciones del taller.
