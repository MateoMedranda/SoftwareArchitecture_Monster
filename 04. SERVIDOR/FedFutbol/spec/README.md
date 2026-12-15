# Especificacion Spec-Kit - Servicio Partidos (FedFutbol)

## Alcance

**FedFutbol** es el sistema independiente "Federacion de Futbol" del proyecto
TicketPremium FIFA 2026. Gestiona partidos, localidades y asientos, y expone
servicios web **RESTFUL Java** para TicketPrem y para los clientes.

## Tecnologia

- Java 17
- Jakarta EE 11 (JAX-RS + CDI + Jakarta Persistence)
- Empaquetado WAR
- MySQL 8.x (base unificada `defaultdb`)
- Prueba local con Payara Micro / Docker Compose

## Responsabilidades

1. Modelo: `PartidosFutbol`, `LocalidadesPartido`, `AsientosPartido`.
2. WS REST 1: `GET /api/partidos` lista partidos con fecha >= actual.
3. WS REST 2: `GET /api/partidos/{codigo}/localidades` lista localidades con
   disponibilidad > 0 y su precio.
4. WS REST 3: `POST /api/partidos/{codigo}/localidades/{localidad}/decrementar`
   decrementa la disponibilidad de forma atomica.
5. Consulta de asientos por localidad de partido.

## Base de datos

- Script unificado: `Scripts/00_UnifiedDB_MySQL.sql`
- Tablas propias: `PartidosFutbol`, `LocalidadesPartido`, `AsientosPartido`
- Se comparte la misma base con TicketPrem; las tablas usan nombres distintos
  para evitar colisiones.

## Estructura MVC

```
src/main/java/ec/edu/monster/fedfutbol/
  model/        Entidades JPA (Modelo)
  dao/          Acceso a datos con EntityManager
  service/      Logica de negocio (Controlador de servicio)
  web/          Recursos JAX-RS y DTOs (Vista/API)
  config/       CDI, persistencia, Jackson, CORS y transacciones
```

## Entregables

- Codigo fuente Jakarta EE del servicio REST.
- Contrato de endpoints en `spec/api.md`.
- WAR `FedFutbol.war`.
- Dockerfile y servicio en `docker-compose.yml`.
- Base de datos unificada con 104 partidos, localidades y asientos.
