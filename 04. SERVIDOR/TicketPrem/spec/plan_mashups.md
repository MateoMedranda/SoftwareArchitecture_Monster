# Plan e implementación: mashups de mapas, monedas y pagos QR

## Alcance

Cambios confinados al servidor `TicketPrem` y sus recursos estáticos. Los clientes existentes no se modifican. Esta carpeta de plan describe la integración y su contrato; `src/main/webapp/mashups/` contendrá pantallas servidas por TicketPrem.

## Integraciones

1. **Mapa y rutas (OSRM):** se guardan latitud/longitud de cada estadio y se ofrece una ruta de conducción desde coordenadas de origen a un estadio. OSRM se consulta solo desde el backend; su URL será configurable.
2. **Conversión referencial (Frankfurter):** convertir un total facturado desde USD a una moneda disponible, con tipo y fecha publicados por Frankfurter. No altera los importes almacenados ni recalcula impuestos.
3. **Pago QR:** crear una intención QR asociada a una factura, con importe USD, referencia y expiración. El registro queda `PENDIENTE`; TicketPrem no declara pagado el importe hasta recibir confirmación autenticada de una pasarela. Las credenciales y contrato de la pasarela deben configurarse por entorno.
4. **Pantallas:** prototipo web servido por el WAR que permite elegir factura/moneda/origen y visualizar cotización, QR y ruta.

## Rutas REST propuestas

- `GET /api/mapa/estadios/{codigo}/ruta?origenLat=...&origenLon=...`
- `GET /api/monedas/convertir?monto=...&base=USD&destino=EUR`
- `POST /api/pagos/qr/checkout` con `{ "clienteCedula": "...", "asientos": ["TK-..."] }`
- `POST /api/pagos/qr` con `{ "facturaNumero": "FAC-..." }` para regenerar el QR de una intención activa
- `GET /api/pagos/{id}` para consultar estado
- `POST /api/pagos/{id}/confirmacion` reservado para callback firmado del proveedor; deshabilitado hasta configurar secreto de webhook.

## Datos y despliegue

- Se añaden `Direccion`, `Latitud` y `Longitud` a `Estadios`. Aplicar `Scripts/04_TicketPrem_Mashups_MySQL.sql` una vez en las bases ya creadas y actualizar los datos de los estadios existentes.
- Nuevas intenciones QR se guardan en `PagosQR`; el importe se obtiene de la factura y es inmutable.
- Configuración: `OSRM_BASE_URL`, `FRANKFURTER_BASE_URL`, `TICKETPREM_QR_MERCHANT_ID`, `TICKETPREM_QR_PAYMENT_URI_TEMPLATE`, `TICKETPREM_QR_WEBHOOK_SECRET`.
- Sin `TICKETPREM_QR_PAYMENT_URI_TEMPLATE`, el QR usa `ticketpremium://` en modo demo y no mueve dinero. Con proveedor, define su plantilla de URI con `{merchant}`, `{reference}`, `{invoice}`, `{amount}` y `{currency}` y configura el secreto HMAC del callback.

## Estado

- [x] Documentar plan y contratos
- [x] Añadir direcciones, coordenadas/migración y rutas OSRM
- [x] Añadir conversión con Frankfurter
- [x] Añadir pago QR persistente, reserva/liberación de asientos y confirmación firmada
- [x] Añadir pantallas web y documentación API
- [x] Compilar el WAR y revisar empaquetado (`mvn -DskipTests package`)

## Límites

El mashup de referencia indicado por el usuario no contiene archivos en el espacio de trabajo disponible. Sin credenciales ni especificación del adquirente QR, no es posible liquidar pagos reales; el servidor crea solicitudes pendientes y requiere un callback firmado de una integración bancaria configurada.
