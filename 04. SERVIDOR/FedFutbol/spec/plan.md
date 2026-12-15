# Plan - Servicio Partidos (FedFutbol)

## Hitos

| Hito | Semana | Descripcion | Estado |
|------|--------|-------------|--------|
| H1 | 1 | Base unificada MySQL (DDL + DML) | completado |
| H2 | 2 | Entidades JPA y DAOs (PartidosFutbol, LocalidadesPartido, AsientosPartido) | completado |
| H3 | 3 | Implementacion de los 3 servicios web RESTFUL | completado |
| H4 | 4 | Revision de compilacion del WAR | completado |
| H5 | 5 | Dockerizacion y docker-compose de prueba | completado |

## Criterios de aceptacion

- Base unificada poblada con 104 partidos, 312 localidades y 6240 asientos.
- `GET /api/partidos` devuelve solo partidos con fecha >= actual.
- `GET /api/partidos/{codigo}/localidades` devuelve localidades con
  disponibilidad > 0 y su precio.
- `POST .../decrementar` decrementa la disponibilidad de forma atomica y
  responde 409 si no hay cupo.
- El proyecto compila con Maven y genera `target/FedFutbol.war`.
