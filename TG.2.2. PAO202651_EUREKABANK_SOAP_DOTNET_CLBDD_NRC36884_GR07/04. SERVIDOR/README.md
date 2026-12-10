# Servidor SOAP .NET

Se ejecuta con .NET 10. Desde la raíz: `dotnet run --project "04. SERVIDOR/EurekaBank.Server" --no-launch-profile`.

Escucha en http://localhost:51241. `/health` devuelve 200 cuando conecta con SQL Server.

La conexión está en `.development.env`, en la raíz del proyecto. `ConnectionStrings__EurekaBank` permite cambiar a SQL Server en la nube sin tocar código. Reinicia el servidor después de cambiarla. Para publicar, indica `EUREKABANK_ENV_FILE` con una ruta accesible al servidor o configura las mismas variables en el servicio/IIS.

Los scripts y Docker Compose de la base están únicamente en `03. BDD`. Consulta el README de la raíz para las cuentas iniciales y las funciones del taller.

## Conexiones desde el celular o la red

En Visual Studio selecciona el perfil del proyecto `EurekaBank.Server` (Kestrel). Escucha en `0.0.0.0` y acepta conexiones desde la red en el mismo puerto. IIS Express conserva su configuración local.

En la app móvil configura `http://IP_DE_TU_PC:51241/EurekaBankSoap.svc`. Usa la IPv4 de Wi-Fi/Ethernet que muestre `ipconfig`. `0.0.0.0` es la dirección de escucha; el celular debe usar la IP real de tu PC. Ambos equipos deben estar en una red que permita comunicarse entre ellos.

Antes de recompilar, detén la depuración o la instancia de este servidor que esté ejecutándose. Un proceso `EurekaBank.Server.exe` abierto bloquea la copia del ejecutable. Solo debe ejecutarse una instancia por puerto.
