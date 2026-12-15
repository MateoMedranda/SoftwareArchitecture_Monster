# Especificacion Spec-Kit - Servicio Tickets (TicketPrem)

## Alcance

**TicketPrem** es el sistema independiente "TicketPremium" del proyecto FIFA
2026. Gestiona venta de boletos, catalogo, clientes, facturacion, credito y
reportes. Expone servicios web **RESTFUL Java** y consume los servicios REST de
FedFutbol.

## Tecnologia

- Java 17
- Jakarta EE 11 (JAX-RS + CDI + Jakarta Persistence)
- Empaquetado WAR
- MySQL 8.x (base unificada `defaultdb`)
- Cliente REST estandar Jakarta (`jakarta.ws.rs.client`)
- Prueba local con Payara Micro / Docker Compose

## Responsabilidades

1. CRUD REST de paises, estadios, localidades, partidos y clientes.
2. Facturacion con subtotal, descuento del 12% en efectivo, IVA 15% y total.
3. Pago con Credito Directo integrado al modulo de credito.
4. Evaluacion de sujeto de credito y monto maximo aprobado.
5. Tabla de amortizacion con cuota fija, tasa anual 16.5% y plazo 3-18 meses.
6. Reporte "Resumen de Ventas de un Partido".
7. Consulta/proxy de partidos y localidades de FedFutbol (integracion REST).
8. Sincronizacion de disponibilidad en FedFutbol al vender asientos.
9. Mashups de ruta a estadios (OSRM), conversión referencial de divisas (Frankfurter) e intención de pago QR para móvil/web.

## Base de datos

- Script unificado: `Scripts/00_UnifiedDB_MySQL.sql`
- Tablas de catalogo: `Paises`, `Estadios`, `Localidades`, `Partidos`,
  `Clientes`, `Asientos`, `Facturas`, `DetallesFactura`.
- Tablas de credito/core: `BancoClientes`, `Cuentas`, `Movimientos`,
  `Creditos`, `Amortizaciones`.
- `Estadios` mantiene dirección y coordenadas para el mapa; `PagosQR` persiste
  las intenciones y su estado de confirmación.
- La misma base es usada por FedFutbol; las tablas no colisionan.

## Estructura MVC

```
src/main/java/ec/edu/monster/ticketprem/
  model/        Entidades JPA (Modelo)
  dao/          Acceso a datos con EntityManager
  service/      Reglas de negocio, facturacion, credito e integracion REST
  web/          Recursos JAX-RS y DTOs (Vista/API)
  config/       CDI, persistencia, Jackson, CORS y transacciones
```

## Entregables

- Codigo fuente Jakarta EE del servicio REST.
- Contrato de endpoints en `spec/api.md`.
- WAR `TicketPrem.war`.
- Dockerfile y servicio en `docker-compose.yml`.
- Reporte de ventas y modulo de credito operativos a nivel de servicio.
