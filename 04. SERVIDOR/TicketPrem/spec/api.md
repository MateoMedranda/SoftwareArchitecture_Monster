# Contrato REST - TicketPrem

Base local Payara HTTPS: `https://localhost:8181/TicketPrem/api`.

## Catalogo (CRUD)

| Recurso | Endpoints |
|---------|-----------|
| Paises | `GET/POST /api/paises`, `GET/PUT/DELETE /api/paises/{codigo}` |
| Estadios | `GET/POST /api/estadios`, `GET/PUT/DELETE /api/estadios/{codigo}` |
| Localidades | `GET/POST /api/localidades`, `GET/PUT/DELETE /api/localidades/{codigo}` |
| Partidos | `GET/POST /api/partidos`, `GET/PUT/DELETE /api/partidos/{codigo}` |
| Clientes | `GET/POST /api/clientes`, `GET/PUT/DELETE /api/clientes/{cedula}` |

Filtros: `GET /api/estadios?pais=USA`, `GET /api/localidades?estadio=EST-001`.
Asientos: `GET /api/partidos/{codigo}/asientos?estado=LIBRE` y
`GET /api/partidos/{codigo}/localidades/{localidadCodigo}/asientos`.

## Facturacion

`POST /api/facturas`

```json
{
  "clienteCedula": "1712345678",
  "metodoPago": "EFECTIVO",
  "asientos": ["TK-PAR-001-LOC-EST-012-1-01"],
  "plazoMeses": 6
}
```

- Efectivo: descuento 12%.
- Credito: requiere cliente sujeto de credito y plazo 3-18.
- IVA: 15%.
- Respuesta incluye numero, subtotal, descuento, iva, total, detalles y, si
  aplica, el credito con su tabla de amortizacion.

`GET /api/facturas`, `GET /api/facturas?cliente={cedula}`,
`GET /api/facturas/{numero}`.

## Credito

- `GET /api/credito/evaluar?cedula=1712345678`
- `POST /api/credito/simular` con `{ "monto": 1000, "plazoMeses": 6 }`
- `POST /api/credito/solicitar` con
  `{ "cedula": "1712345678", "monto": 1000, "plazoMeses": 6 }`
- `GET /api/credito/clientes/{cedula}`

## Reportes

`GET /api/reportes/ventas/partido/{codigo}`

## Mashups móvil y web

- `GET /api/mapa/estadios/{codigo}/ruta?origenLat=...&origenLon=...` devuelve dirección, distancia, duración, instrucciones y geometría GeoJSON. Consume OSRM desde TicketPrem.
- `GET /api/monedas/convertir?monto=125.50&base=USD&destino=EUR` devuelve importe equivalente, tasa y fecha. Es una referencia Frankfurter y no modifica la factura, cuyo total continúa en USD.
- `POST /api/pagos/qr/checkout` con `{ "clienteCedula": "...", "asientos": ["TK-..."] }` crea la factura QR pendiente, reserva los asientos por 15 minutos y responde el PNG QR como `data:image/png;base64,...`.
- `POST /api/pagos/qr` con `{ "facturaNumero": "FAC-..." }` vuelve a mostrar el QR de una factura QR que siga pendiente.
- `GET /api/pagos/{id}` consulta el estado.
- `POST /api/pagos/{id}/confirmacion` recibe `{ "estado": "PAGADO" }` y `X-TicketPrem-Signature`, la firma HMAC-SHA256 hexadecimal de `id|PAGADO|importe`. Se rechaza si no se configura `TICKETPREM_QR_WEBHOOK_SECRET`.

Sin configuración del proveedor, el QR es demostrativo y no mueve dinero. Con integración, define `TICKETPREM_QR_PAYMENT_URI_TEMPLATE` con `{merchant}`, `{reference}`, `{invoice}`, `{amount}` y `{currency}`, y configura `TICKETPREM_QR_WEBHOOK_SECRET`. Al confirmarse el callback, la factura cambia a `QR`, los asientos se venden y se sincroniza su disponibilidad con FedFutbol. Las reservas vencidas se liberan automáticamente.

La nueva pantalla está en `/TicketPrem/mashups/`. Para una base existente, ejecutar una vez `Scripts/04_TicketPrem_Mashups_MySQL.sql` antes de desplegar el WAR actualizado. Para bases nuevas, `Scripts/00_UnifiedDB_MySQL.sql` ya crea los campos; aplicar igualmente el script de migración solo en bases preexistentes sin esos campos.

Variables de integración: `OSRM_BASE_URL` (por defecto `https://router.project-osrm.org`), `FRANKFURTER_BASE_URL` (por defecto `https://api.frankfurter.dev/v2`), `TICKETPREM_QR_MERCHANT_ID`, `TICKETPREM_QR_PAYMENT_URI_TEMPLATE` y `TICKETPREM_QR_WEBHOOK_SECRET`.

## Integracion FedFutbol

- `GET /api/fifa/partidos`
- `GET /api/fifa/partidos/{codigo}/localidades`
- `GET /api/fifa/estado`
