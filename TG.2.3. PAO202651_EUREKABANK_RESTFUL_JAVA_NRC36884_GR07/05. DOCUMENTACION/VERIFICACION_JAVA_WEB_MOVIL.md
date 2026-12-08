# Verificación Java web y móvil — 2026-12-08

- RESTful renombrado a TG.2.3; se conservaron 2.817 archivos. No quedó una carpeta TG.1.3 residual.
- MySQL conserva el volumen eurekabank_rest_mysql_integrado_data: 9 agencias totales, 8 activas y los mismos saldos de las cinco cuentas antes y después del renombrado.
- SOAP y REST: 14 comprobaciones correctas después del cambio de ruta (WSDL, login, cuentas propias, conversión USD/EUR, QR e historial).
- Antes del renombrado: 19 comprobaciones con pagos de demostración de USD 0,01, repetición idempotente y anulación. Los pagos quedaron anulados.
- Web, ambos protocolos: login, tres cuentas, conversión de saldo, validación QR, historial, ocho agencias, ruta OSRM, administración e imagen PNG comprobados con Edge.
- Android, ambos protocolos: assembleDebug y lintDebug correctos; el análisis mantiene avisos no bloqueantes de estilo y compatibilidad de herramientas.
- Emulador: RESTful y SOAP comprobaron login, conversión con tasa/fecha, validación QR, selección de cuenta e historial. El catálogo de ocho agencias se verificó en ambos; SOAP también calculó una ruta OSRM dentro del WebView.
- El lector de accesibilidad del emulador falló al inspeccionar el WebView SOAP; el catálogo y la ruta se comprobaron mediante su depurador. No fue un fallo de la aplicación.
- Los dos clientes web responden HTTP 200 en 127.0.0.1:9081 tras reconfigurar los montajes con TG.2.3.

La cámara física y la geolocalización GPS requieren comprobarse en un dispositivo con esos sensores. Las pruebas utilizaron el contenido manual del QR y un origen manual en Quito. Frankfurter, los mapas y OSRM requieren conexión a Internet.

Para repetir las comprobaciones, consulte JAVA_WEB_MOVIL.md y 04. SERVIDOR/verificar-java-integrado.ps1 en TG.2.3.
