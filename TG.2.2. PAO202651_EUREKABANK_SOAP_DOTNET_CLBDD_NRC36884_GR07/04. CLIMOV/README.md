# Cliente Android SOAP

Usa .NET 10 MAUI y Android. Incluye el logo, selección de cuentas, conversión de saldos, cámara para QR de importe fijo, comprobantes, historial, comercios/clientes para administración y agencias con rutas.

El identificador es `ec.edu.eurekabank.mobile.soap`. Se instala junto con la otra aplicación del taller sin reemplazarla. El APK firmado de desarrollo se genera en `EurekaBank.Mobile/bin/Debug/net10.0-android/ec.edu.eurekabank.mobile.soap-Signed.apk`.

Inicia SQL Server y el servidor SOAP. En el emulador usa `http://10.0.2.2:51241/EurekaBankSoap.svc`. La opción de configuración de la app guarda la URL solo en este dispositivo. En un teléfono real reemplaza `10.0.2.2` por la IP de tu PC y permite el puerto del servidor en la red local. El servidor debe escuchar en esa interfaz. Cuando cambies únicamente la base a la nube, la URL de la app se mantiene: solo cambia la conexión del servidor en `.development.env`.

Abre `EurekaBank.Mobile/EurekaBank.Mobile.csproj` en Visual Studio con .NET MAUI y Android para .NET 10. Si aparece `NETSDK1147`, restaura o repara esa carga desde Visual Studio o ejecuta `dotnet workload restore` con los permisos solicitados. Esta máquina tenía manifiestos de una versión más nueva que sus herramientas instaladas; los APK fueron compilados con las herramientas locales compatibles. Las salidas temporales de SOAP y REST son diferentes.

Permite cámara al escanear y ubicación al buscar agencias cercanas. Puedes pegar el token/enlace del QR y escribir el origen del recorrido si no dispones de esos permisos. No necesitas claves de API para Frankfurter, OpenStreetMap u OSRM; sí acceso a Internet. Falta verificar cámara y GPS en tu teléfono físico.
