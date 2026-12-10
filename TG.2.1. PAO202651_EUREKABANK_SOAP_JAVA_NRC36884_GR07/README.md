# EurekaBank SOAP Java · TG.2.1

El taller ampliado incluye conversión, pagos QR, comercios y agencias/rutas en web y Android, usando operaciones SOAP tipadas.

Consulte [instalación y uso](05.%20DOCUMENTACION/JAVA_WEB_MOVIL.md) y [verificación](05.%20DOCUMENTACION/VERIFICACION_JAVA_WEB_MOVIL.md). Los contenedores locales se administran desde el proyecto RESTful TG.2.3; ambos proyectos comparten la base de demostración.


La sincronización Android usa Gradle 8.9 y JDK 17, acordes con Android Gradle Plugin 8.7.3. En Android Studio el Gradle JDK se toma de `GRADLE_LOCAL_JAVA_HOME`; en esta máquina apunta al JDK 17 instalado. Vuelve a sincronizar el proyecto después del cambio. Ambos APK Java compilaron con esta configuración.

En la web se corrigió el estilo general de iconos para que no limite el SVG de Leaflet a 22 píxeles. Las rutas rápida/corta y su trazo visible se comprobaron en Payara, conservando el puerto 9080. Si el navegador mantiene el CSS anterior, actualiza con Ctrl+F5.
