# Taller ampliado: SOAP y RESTful Java

Proyectos: `TG.2.1` (SOAP) y `TG.2.3` (RESTful). Ambos usan la base MySQL local `eurekabank_db` y mantienen aplicaciones web y APK independientes.

## Acceso local

Ejecute los comandos de Docker y verificación desde la raíz de **TG.2.3**. SOAP TG.2.1 comparte estos contenedores y la misma base local.

El puerto 9080 de localhost está ocupado por otro proyecto. EurekaBank usa un proxy Docker limitado al equipo local en 9081; Payara conserva internamente el puerto 8080.

```powershell
docker start arquitectura_payara eurekabank_rest_mysql
docker compose -f '04. SERVIDOR/docker-compose.http.yml' up -d
```

- Web RESTful: <http://127.0.0.1:9081/EUREKABANK_CLIWEB_RESTFUL/login.xhtml>
- Web SOAP: <http://127.0.0.1:9081/EUREKABANK_CLIWEB_SOAP/login.xhtml>
- API REST: <http://127.0.0.1:9081/EUREKABANK-RESTFUL/api>
- WSDL del taller: <http://127.0.0.1:9081/MashupServicio/MashupControlador?wsdl>

El proxy requiere la red Docker `arquitectura_network` y el contenedor `arquitectura_payara`. Se puede ajustar `PAYARA_NETWORK` y `JAVA_HTTP_PORT` en la configuración local. No requiere borrar ni recrear la base de datos.

## Funciones disponibles en web y móvil

| Función | Uso |
|---|---|
| Conversión | Consultar un importe o saldo USD en otra moneda con tasa y fecha de Frankfurter; no modifica el saldo. |
| Pago QR | Cámara o contenido manual; validación del comercio; selección de cuenta e importe; confirmación y comprobante. |
| Historial QR | Consultar pagos anteriores y volver a abrir un comprobante. ADMIN puede anular un pago confirmado. |
| Comercios y códigos | ADMIN registra comercios, consulta sus códigos y genera un QR de 30 días con imagen imprimible. |
| Agencias y rutas | Catálogo de agencias activas, búsqueda, ubicación autorizada o coordenadas manuales, Leaflet/OpenStreetMap y alternativas OSRM por tiempo y distancia. |

En el móvil, el mapa se carga desde recursos locales y Java consulta el catálogo por el protocolo correspondiente. El JWT no se comparte con los proveedores de mapas. Los errores de conexión permiten actualizar el catálogo y elegir el origen manualmente.

## Android

Abra `04. CLIMOV/EUREKABANK_CLIMOV` de cada proyecto con Android Studio. Se requieren SDK 35 y JDK 17. El wrapper fija JDK 17 para evitar errores del analizador Android con JDK 25.

- RESTful: applicationId `ec.edu.monster.eurekabank.restful`; URL por defecto `http://10.0.2.2:9081/EUREKABANK-RESTFUL/api`.
- SOAP: applicationId `ec.edu.monster.eurekabank.soap`; URL por defecto `http://10.0.2.2:9081`.
- Ambos APK se pueden instalar juntos. La dirección se puede editar en la pantalla de acceso.
- APK de desarrollo: `app/build/outputs/apk/debug/app-debug.apk` de cada proyecto.

```powershell
.\gradlew.bat :app:assembleDebug :app:lintDebug
```

El acceso 9081 está limitado a localhost y al emulador. Para probar un teléfono físico, use `adb reverse tcp:9081 tcp:9081` y configure `http://127.0.0.1:9081` como host, conservando `/EUREKABANK-RESTFUL/api` en RESTful.

## Contrato SOAP

Namespace: `http://servicios.monster.edu.ec/`. Login conserva `LoginServicio/LoginControlador`; la respuesta es `respuestaLogin`. En operaciones protegidas, envíe el JWT en `<s:token>` dentro de `soap:Header`.

`MashupServicio/MashupControlador` expone:

- `convertir(importe, origen, destino)` → `conversion`.
- `listarAgencias()` → lista `agencia`, pública.
- `validarQR(contenido)` → `codigoQR`.
- `pagarQR(contenido, cuentaOrigenId, importe, claveIdempotencia)` → `pago`.
- `historialPagosQR(establecimientoId?)`, `comprobantePagoQR(pagoId)` y `anularPagoQR(pagoId)` → `pago`.
- `listarEstablecimientos`, `registrarEstablecimiento(solicitud)`, `generarQR(establecimientoId, diasVigencia?)`, `listarCodigosQR(establecimientoId)` e `imagenQR(qrId)`.

Los DTO son XML tipado; los importes son decimales y las fechas están adaptadas para JAXB. SOAP ejecuta la misma lógica JDBC de débito/crédito, validación, idempotencia y anulación que REST; no realiza llamadas a la API REST.

## Configuración y comprobaciones

En Payara, `ENV_FILE=/opt/payara/.development.env` contiene la conexión MySQL y el secreto JWT compartido. Dentro del contenedor, MySQL usa `host.docker.internal:3308`. En Windows, la conexión usa `127.0.0.1:3308`. Los WAR excluyen `.development.env`.

Los clientes web usan `EUREKABANK_URL` para REST y `EUREKABANK_SOAP_URL` para SOAP. Dentro de Payara, las direcciones son `http://127.0.0.1:8080/EUREKABANK-RESTFUL/api` y `http://127.0.0.1:8080`, respectivamente.

```powershell
& '04. SERVIDOR/verificar-java-integrado.ps1'
# Solo sobre la base de demostración: prueba USD 0,01, reintenta y anula.
& '04. SERVIDOR/verificar-java-integrado.ps1' -ProbarPago
```

La verificación recorre SOAP y REST, comprueba autenticación, catálogo, conversión y QR. Con `-ProbarPago`, crea un pago por protocolo, comprueba la idempotencia y lo anula; se conservan los registros de auditoría.

Credenciales de demostración: `CLIENTE1 / Cliente1*2026` y `MONSTER / MONSTER9` (ADMIN). El QR demo contiene `EUREKABANK|PAY|ba63ecb3-05b2-533a-93d5-eb886e577b22`.
## Nombres para NetBeans y convivencia de aplicaciones

| Nombre del proyecto en NetBeans | WAR y módulo de Payara | Contexto HTTP |
|---|---|---|
| EurekaBank SOAP - Servidor (TG.2.1) | EUREKABANK-SOAP | /EUREKABANK-SOAP |
| EurekaBank SOAP - Cliente Web (TG.2.1) | EUREKABANK_CLIWEB_SOAP | /EUREKABANK_CLIWEB_SOAP |
| EurekaBank RESTful - Servidor (TG.2.3) | EUREKABANK-RESTFUL | /EUREKABANK-RESTFUL |
| EurekaBank RESTful - Cliente Web (TG.2.3) | EUREKABANK_CLIWEB_RESTFUL | /EUREKABANK_CLIWEB_RESTFUL |

Los POM declaran el nombre del proyecto y `netbeans.hint.displayName`; los descriptores web incluyen `display-name` y `module-name`. Si los proyectos estaban abiertos, ciérrelos y vuelva a abrirlos para recargar sus nombres. Ejecute Clean and Build y despliegue cada WAR con su propio nombre.

Los APK compilados tienen identidades diferentes:

- SOAP: `ec.edu.monster.eurekabank.soap`, etiqueta `EUREKABANK SOAP`.
- RESTful: `ec.edu.monster.eurekabank.restful`, etiqueta `EUREKABANK RESTFUL`.

Se comprobaron también las autoridades de los proveedores Android y los permisos propios: cada APK usa su applicationId como prefijo. Los dos archivos `app-debug.apk` se generan en las carpetas de sus respectivos proyectos; instalar uno no sustituye al otro.

Verificación de este cambio: los cuatro proyectos Maven compilaron; sus WAR contienen cuatro nombres de módulo y contextos distintos. Se inspeccionaron los manifiestos de los APK generados.

Referencia de la propiedad de visualización: [NetBeans Maven HINT_DISPLAY_NAME](https://bits.netbeans.org/29/javadoc/org-netbeans-modules-maven/org/netbeans/modules/maven/api/Constants.html#HINT_DISPLAY_NAME).
