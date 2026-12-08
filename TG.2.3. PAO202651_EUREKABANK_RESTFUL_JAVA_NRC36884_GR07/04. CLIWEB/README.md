# Cliente web EurekaBank

Incluye banca, conversiones, Pago QR y Agencias y rutas. Los dos enlaces se conservan en el panel tras integrar principal con la rama de rutas.

La conexion REST se configura con la propiedad JVM `-DEUREKABANK_URL=...` o la variable de entorno `EUREKABANK_URL`, en ese orden. Si no estan definidas, lee el archivo indicado por `EUREKABANK_CLIENT_ENV_FILE` o `ENV_FILE` (propiedad JVM o variable de entorno); despues intenta `.development.env` en el directorio de trabajo y el recurso empaquetado. Un archivo explicito inexistente produce un mensaje de configuracion, sin cambiar silenciosamente de servidor. Admite el host, el contexto del servidor o la ruta completa de la API. Ejemplo para un cliente fuera de Docker:

```text
-DEUREKABANK_URL=http://localhost:9080/EUREKABANK-RESTFUL/api
```

Si ambos WAR estan en el mismo Payara Docker, la URL interna predeterminada es `http://127.0.0.1:8080/EUREKABANK-RESTFUL/api`. El navegador entra por `http://localhost:9080/EUREKABANK_CLIWEB_RESTFUL/login.xhtml`; el puerto externo no sustituye al puerto interno de la llamada entre WAR.

El archivo local `EUREKABANK_CLIWEB/.development.env` contiene la URL externa para ejecutar el cliente fuera de Docker. Configura `EUREKABANK_CLIENT_ENV_FILE` con su ruta para utilizarlo desde NetBeans/Payara. Cuando ambos WAR comparten Payara, pueden compartir `ENV_FILE`, cuyo `EUREKABANK_URL` debe apuntar al puerto interno del servidor.

Pruebas de regresion: `mvn test` verifica normalizacion de URL y manejo de errores HTTP; `src/test/browser/integracion-merge.e2e.cjs` comprueba login, cuentas, validacion de QR y navegacion a agencias sin confirmar pagos ni conversiones. El script de navegador necesita Playwright y Edge y permite configurar `PLAYWRIGHT_MODULE` y `EUREKABANK_WEB_URL`.
