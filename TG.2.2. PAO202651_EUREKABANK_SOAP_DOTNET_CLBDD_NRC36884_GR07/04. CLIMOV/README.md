# Cliente Android SOAP

Usa .NET 10 MAUI y Android. Incluye el logo, selección de cuentas, conversión de saldos, cámara para QR de importe fijo, comprobantes, historial, comercios/clientes para administración y agencias con rutas.

El identificador es `ec.edu.eurekabank.mobile.soap`. Se instala junto con la otra aplicación del taller sin reemplazarla. El APK firmado de desarrollo se genera en `EurekaBank.Mobile/bin/Debug/net10.0-android/ec.edu.eurekabank.mobile.soap-Signed.apk`.

Inicia SQL Server y el servidor SOAP. En el emulador usa `http://10.0.2.2:51241/EurekaBankSoap.svc`. La opción de configuración de la app guarda la URL solo en este dispositivo. En un teléfono real reemplaza `10.0.2.2` por la IP de tu PC y permite el puerto del servidor en la red local. El servidor debe escuchar en esa interfaz. Cuando cambies únicamente la base a la nube, la URL de la app se mantiene: solo cambia la conexión del servidor en `.development.env`.

Abre `EurekaBank.Mobile/EurekaBank.Mobile.sln` en Visual Studio. La instalación Android de .NET 10 ya quedó reparada y los dos APK se compilaron con el SDK registrado, sin manifiestos temporales. Guarda los cambios y vuelve a abrir la ventana de Visual Studio que tenga la solución móvil para que recargue las capacidades Android. Elige `net10.0-android` y tu dispositivo en el selector de ejecución.

Se retiraron los perfiles genéricos de escritorio/WSL que sustituían el selector Android. El proyecto debe ser `EurekaBank.Mobile` como proyecto de inicio. Si aún no aparece el teléfono, comprueba `Herramientas > Android > Símbolo del sistema de ADB > adb devices`; debe figurar como `device`. Si indica `unauthorized`, desbloquea el celular y acepta la depuración USB. Android Studio y Visual Studio necesitan esa misma autorización.

Permite cámara al escanear y ubicación al buscar agencias cercanas. Puedes pegar el token/enlace del QR y escribir el origen del recorrido si no dispones de esos permisos. No necesitas claves de API para Frankfurter, OpenStreetMap u OSRM; sí acceso a Internet. Falta verificar cámara y GPS en tu teléfono físico.

## SDK y compilación para el teléfono

La plataforma Android API 36 y Command-line Tools 19.0 se instalaron en `C:/Users/USER/AppData/Local/Android/Sdk`; también están disponibles Build-tools 36.0.0 y Platform-tools. Ambos proyectos tienen esa ruta y JDK 17 en su archivo local `.csproj.user`. El APK incluye ARM de 32/64 bits y x64 para el emulador, con todos sus ensamblados incluidos.

Después de esta corrección, vuelve a abrir la solución móvil en Visual Studio para actualizar la comprobación de SDK. Puedes compilar con `Compilar > Compilar solución` (Ctrl+Mayús+B) aunque el celular esté desconectado. Para instalar y ejecutar: conecta el TECNO, acepta depuración USB, selecciona `TECNO LG7n` junto al botón verde y pulsa F5. El dispositivo aparece en ese menú mientras esté conectado y autorizado.
