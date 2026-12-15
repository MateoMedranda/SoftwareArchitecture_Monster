# Plan - Servicio Tickets (TicketPrem)

## Hitos

| Hito | Semana | Descripcion | Estado |
|------|--------|-------------|--------|
| H1 | 1 | Base unificada MySQL (DDL + DML) | completado |
| H2 | 2 | Entidades JPA y DAOs del catalogo y clientes | completado |
| H3 | 3 | CRUD REST de las 5 entidades | completado |
| H4 | 4 | Facturacion con IVA y pago efectivo/credito | completado |
| H5 | 5 | Modulo de credito: reglas, cupo y tabla de amortizacion | completado |
| H6 | 6 | Integracion REST con FedFutbol (partidos y disponibilidad) | completado |
| H7 | 7 | Reporte "Resumen de Ventas de un Partido" | completado |
| H8 | 8 | Revision de compilacion del WAR y docker-compose de prueba | completado |

## Criterios de aceptacion

- CRUD REST funcional para paises, estadios, localidades, partidos y clientes.
- Factura con subtotal, descuento (12% si efectivo), IVA (15%) y total.
- Modulo de credito con evaluacion, cupo maximo y tabla de amortizacion
  (cuota fija, plazo 3-18 meses, 16.5% anual).
- Cliente REST que consume FedFutbol para partidos y localidades.
- Reporte de ventas por partido con localidad, vendidos y total recaudado.
- El proyecto compila con Maven y genera `target/TicketPrem.war`.
