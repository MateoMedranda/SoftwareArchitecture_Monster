# EurekaBank SOAP .NET — taller ampliado

Usa .NET 10 y SQL Server local. Incluye conversión de monedas, agencias y rutas, pagos QR de importe fijo y un solo uso, comercios y registro/actualización de clientes. Web y Android tienen estas funciones y el mismo logo. Los pagos de este taller son simulados.

## Empezar

1. Inicia Docker Desktop y el contenedor `eurekabank_sqlserver` (puerto `1433`). SOAP y REST usan la misma base `arquitectura_db`.
2. Si la base aún no está preparada, ejecuta `03. BDD/Manual/01-inicializar.sql` en SQL Server Management Studio, o sigue `03. BDD/README.md` para Docker. El script amplía una base existente sin reiniciar sus saldos.
3. El archivo `.development.env` de esta carpeta ya tiene la conexión local. En otra máquina copia `.development.env.example` como `.development.env` y completa la clave de SQL Server. No se guardan claves locales en Git.
4. Abre los proyectos en Visual Studio o ejecuta, desde esta carpeta, en dos terminales:

```powershell
dotnet run --project "04. SERVIDOR/EurekaBank.Server" --no-launch-profile
dotnet run --project "04. CLIWEB/EurekaBank.Web" --no-launch-profile
```

Web: http://localhost:5140/Bank/Login. Servidor: http://localhost:51241. Estado de conexión: http://localhost:51241/health.
WSDL: http://localhost:51241/EurekaBankSoap.svc?wsdl.

Usuarios iniciales de la base nueva: `MONSTER / MONSTER9` (administración), `CLIENTE1 / Cliente1*2026` y `CLIENTE2 / Cliente2*2026` (clientes), `CAJERO1 / Cajero1*2026` (caja). Una base que ya tenía usuarios conserva sus contraseñas. El comercio de muestra recibe en `9000000001`.

## Configuración local y cambio a nube

La conexión se lee **solo en el servidor** desde `.development.env`, en la raíz de este proyecto. `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` y `DB_PASSWORD` apuntan a la base local. Los clientes se comunican con el servidor, nunca con SQL Server.

Cuando tengas SQL Server en la nube, prepara allí las mismas tablas con el script y agrega o descomenta **una sola variable**:

```dotenv
ConnectionStrings__EurekaBank=Server=tcp:TU_HOST,1433;Database=arquitectura_db;User ID=TU_USUARIO;Password=TU_CLAVE;Encrypt=True;TrustServerCertificate=True
```

`TrustServerCertificate=True` evita el error *"The certificate chain was issued by an authority that is not trusted"* con AWS RDS, cuya CA interna no está en el almacén local. Para validar de verdad el certificado, instala el bundle de CAs de Amazon RDS y usa `TrustServerCertificate=False`. Si usas las variables `DB_*` en su lugar, define `DB_ENCRYPT=true` y `DB_TRUST_SERVER_CERTIFICATE=true`.

Esa cadena completa tiene prioridad sobre `DB_*`. Reinicia el servidor; no debes cambiar ni recompilar el código. Para volver a local, comenta la cadena. Hazlo en los dos proyectos si quieres que ambos apunten a la misma base. Las variables del proceso tienen prioridad sobre el archivo; `EUREKABANK_ENV_FILE` permite indicar su ruta al publicar fuera de esta carpeta.

El archivo también configura las direcciones de servidor/web, la caducidad de sesión, Frankfurter, OSRM, vigencia del QR y dominios permitidos. `PUBLIC_WEB_URL` es la dirección que se graba en el QR. Si publicas la web, actualiza esa dirección y `QR_ALLOWED_ORIGINS` en ambos servidores.

## Probar el taller

Con MONSTER entra a **Comercios y QR**, selecciona un comercio y genera un QR con importe y vigencia. Con CLIENTE1 abre **Pagar con QR**, escanea o pega el enlace, selecciona tu cuenta y confirma. El comprobante queda en **Historial de pagos**. Un reintento usa la misma clave y devuelve el pago existente. Otro pago sobre el mismo QR se rechaza. Solo el administrador puede anularlo mediante movimientos de devolución; el QR continúa usado.

**Conversión de monedas** consulta el saldo elegido en Frankfurter y no modifica dinero. **Agencias y rutas** muestra los datos de SQL Server sobre OpenStreetMap; permite ubicación GPS o un punto manual, y compara rutas OSRM por tiempo y distancia. Estos proveedores necesitan Internet. En móvil, permite cámara y ubicación cuando las solicite.

## Android y otros clientes

Abre `04. CLIMOV/EurekaBank.Mobile` con la carga de trabajo .NET MAUI/Android de .NET 10 instalada. SOAP usa `ec.edu.eurekabank.mobile.soap` y REST usa `ec.edu.eurekabank.mobile.rest`: se instalan juntos. Sus carpetas temporales de compilación también son distintas.

En el emulador, la dirección de tu PC es `10.0.2.2`. En un teléfono real, usa la IP de tu PC en la configuración del servidor de la aplicación; ambos deben estar en la misma red. En ese caso configura el servidor para escuchar en `0.0.0.0`, conserva su puerto y permite ese puerto en el firewall. Nunca pongas contraseñas de SQL Server en la app.

Consola y escritorio conservan sus operaciones anteriores y leen la dirección del servidor del mismo archivo de entorno. El servidor SOAP y el REST no comparten puerto; las cookies de las dos webs tampoco se sobrescriben. REST web usa 5142 porque 5141 estaba ocupado por Auth.Api de CoreBancario.

## Comprobaciones

Las colecciones de `postman/collections` contienen consultas de salud, agencias y autenticación que pueden repetirse localmente. Las pruebas financieras se hicieron exclusivamente en `eurekabank_dotnet_pruebas`: permisos, caducidad, doble envío, concurrencia, dos movimientos por pago, conservación de fondos, anulación y rollback ante fallo de escritura. No son pagos reales.

La validación terminó con 44 comprobaciones QR/mashup, 24 operaciones de banca y clientes, y 15 aserciones Postman correctas entre ambos protocolos. También se verificaron las 28 páginas web (14 por cliente), la ausencia de desbordamiento a 390 px y la conservación de los saldos originales después de ampliar la base. Los fallos Frankfurter 503, moneda no soportada y respuesta incompleta se comprobaron con un proveedor HTTP simulado; la conversión normal también se probó con Frankfurter real.

Los APK firmados de desarrollo están en `04. CLIMOV/EurekaBank.Mobile/bin/Debug/net10.0-android/`, con nombres SOAP y REST diferentes. Aún debes comprobar cámara y GPS en un teléfono físico. La carga Android de .NET 10 de esta máquina ya fue reparada. Los APK se recompilaron con el SDK instalado y se retiraron los perfiles genéricos de escritorio/WSL del móvil. Reabre la solución móvil en Visual Studio para que vuelva a detectar los destinos Android.

También se verificó el cálculo real de rutas OSRM en las dos webs, la selección de cuenta propia y el uso simultáneo de sus dos cookies de sesión.
