# Clientes Ticket Premium

Los clientes consumen los servicios REST que corren en Payara dentro de Docker. **phpMyAdmin es solo el administrador de MySQL y no es un servidor de API.** Con el `docker-compose.yml` de la raíz, los puertos publicados son:

| Servicio REST (Payara) | URL desde el equipo anfitrión |
|---|---|
| FedFutbol, partidos y catálogo | `https://localhost:8181/FedFutbol/api` |
| TicketPrem, asientos, facturas y administración | `https://localhost:8181/TicketPrem/api` |

Los clientes implementan `modelos`, `vistas`, `controladores` y `servicios` (o sus equivalentes Kotlin). El catálogo y las localidades vienen de FedFutbol; los identificadores de asientos para compra, facturación, compras y CRUD de partidos vienen de TicketPrem. Así la factura recibe los códigos `TK-...` que reconoce TicketPrem.

## Inicio de sesión y pagos (CliWeb)

CliWeb incluye registro de clientes, inicio/cierre de sesión, reservas, pagos y una vista de administración. El servidor TicketPrem mantiene la sesión y aplica los permisos: el administrador (`MONSTER` / `MONSTER9`) puede listar los pagos de todos; una cuenta cliente solo puede consultar y emitir pagos con su propia cédula. El registro público siempre crea rol `CLIENTE`.

En “Mis pagos”, los clientes consultan sus facturas. Para facturas a crédito pueden abrir la tabla de amortización asociada. La administración muestra todas las facturas, el estado de pago QR y las cuotas disponibles. El checkout QR inicia el flujo de QR del backend.

Para publicar los cambios, reconstruye y despliega los dos WAR en Payara:

```powershell
cd TicketPrem
mvn package
cd ..\Clientes\CliWeb
mvn package
```

Despliega `TicketPrem/target/TicketPrem.war` y `Clientes/CliWeb/target/CliWeb.war`. La base compartida debe tener la tabla `PagosQR` y las columnas `Direccion`, `Latitud` y `Longitud` en `Estadios`; `Scripts/00_UnifiedDB_MySQL.sql` y `Scripts/01_TicketPremiumDB_DDL_MySQL.sql` reflejan ese esquema.

## CliWeb (Jakarta EE 11)

Despliega `CliWeb/target/CliWeb.war` en Payara. Abre `/CliWeb/`. La página usa los endpoints habilitados por CORS en los servicios Payara. Si las APIs no usan las direcciones predeterminadas, configura en la consola del navegador antes de recargar:

```js
localStorage.fedApi = 'https://servidor:8181/FedFutbol/api';
localStorage.ticketApi = 'https://servidor:8181/TicketPrem/api';
```

La interfaz incluye catálogo, mapa de asientos libres/ocupados, carrito de selección, factura en efectivo o crédito, consulta de compras y gestión de partidos.

## CliEsc (Java Swing)

Desde `Clientes/CliEsc`:

```powershell
mvn package
mvn exec:java
```

Para cambiar los destinos de Payara, pasa las propiedades a Maven: `mvn "-Dfed.url=https://servidor:8181/FedFutbol/api" "-Dticket.url=https://servidor:8181/TicketPrem/api" exec:java`.

## CliCon (Java consola)

Desde `Clientes/CliCon`:

```powershell
mvn package
mvn exec:java
```

Acepta `-Dfed.url` y `-Dticket.url` como propiedades de la JVM para cambiar las URLs; por ejemplo `mvn "-Dfed.url=https://servidor:8181/FedFutbol/api" "-Dticket.url=https://servidor:8181/TicketPrem/api" exec:java`.

### Certificado HTTPS de Payara (CliCon y CliEsc)

El error `PKIX path building failed` significa que Java no confía en el certificado que presenta Payara. Afecta por igual a la consola y al escritorio porque ambos usan la validación TLS estándar de Java. No desactives esa validación. Para el Payara local autofirmado, abre `https://localhost:8181` desde el mismo equipo, exporta el certificado desde el navegador y guárdalo como `payara-local.cer` en la carpeta del cliente. Crea el almacén confiable para tu usuario (ajusta la ruta de `keytool` si usas otro JDK):

```powershell
New-Item -ItemType Directory -Force "$env:USERPROFILE\.ticketpremium" | Out-Null
& 'C:\Program Files\Java\jdk-25.0.4\bin\keytool.exe' -importcert -alias payara-local -file .\payara-local.cer -keystore "$env:USERPROFILE\.ticketpremium\truststore.p12" -storetype PKCS12 -storepass changeit -noprompt
```

Los lanzadores Maven de CliCon y CliEsc ya apuntan a ese truststore. Define su contraseña en la sesión y ejecuta el cliente desde su carpeta Maven:

```powershell
$env:TICKETPREM_TRUSTSTORE_PASSWORD = 'changeit'
mvn exec:java
```

En otro equipo, repite la importación. Si Payara cambia el certificado, vuelve a importarlo. Si el servicio usa un certificado emitido por una CA confiable para el dominio configurado, no hace falta este truststore. Para clientes empaquetados que no se inician con Maven, pasa `-Djavax.net.ssl.trustStore`, `-Djavax.net.ssl.trustStorePassword` y `-Djavax.net.ssl.trustStoreType=PKCS12` a la JVM al arrancarlos.

Para facturar, el método debe escribirse exactamente `EFECTIVO` o `CREDITO`; `EFECTUVI` no es un método válido.

## Climov (Android nativo Kotlin)

`Climov` usa Kotlin y Jetpack Compose, sin Flutter. La conexión predeterminada es `https://localhost:8181`. El botón pequeño ⚙ junto al título abre la configuración de Payara; cambia la IP/dominio y las rutas de ambos servicios. La configuración se guarda en el teléfono. En un teléfono físico, `localhost` apunta al propio teléfono, así que escribe la IP de red del equipo donde corre Payara (por ejemplo `https://192.168.1.20:8181`). En el emulador Android, pon `https://10.0.2.2:8181` en el botón ⚙ para llegar al equipo anfitrión.

```powershell
.\gradlew.bat assembleDebug -PpayaraOrigin=https://192.168.1.20:8181
```

La aplicación requiere certificados HTTPS válidos para el dominio o la IP configurados. No desactiva la validación TLS. Si Payara usa un certificado autofirmado, instálalo/configúralo de forma confiable o publica el servicio detrás de un dominio con certificado válido. Por defecto las rutas son `/FedFutbol` y `/TicketPrem`; se pueden cambiar desde el mismo botón de configuración.
