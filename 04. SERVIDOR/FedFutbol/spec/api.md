# Contrato REST - FedFutbol

Base local Payara HTTPS: `https://localhost:8181/FedFutbol/api`.

## 1. Listar partidos disponibles

`GET /api/partidos`

Respuesta `200`:

```json
[
  {
    "codigo": "PAR-001",
    "equipoLocal": "Mexico",
    "equipoVisitante": "Espana",
    "fechaHora": "2026-12-17T18:00:00",
    "estadioCodigo": "EST-012"
  }
]
```

## 2. Listar localidades disponibles

`GET /api/partidos/{codigo}/localidades`

Respuesta `200`:

```json
[
  {
    "codigo": "LP-001-3",
    "descripcion": "General",
    "partidoCodigo": "PAR-001",
    "capacidad": 800,
    "disponibilidad": 800,
    "precioBase": 90.00
  }
]
```

## 3. Decrementar disponibilidad

`POST /api/partidos/{codigo}/localidades/{localidadCodigo}/decrementar?cantidad=1`

Respuesta `200`: localidad con la nueva disponibilidad.
Respuesta `409`: disponibilidad insuficiente.

## 4. Asientos por localidad

`GET /api/partidos/{codigo}/localidades/{localidadCodigo}/asientos`

## 5. Utilidades

- `GET /api/partidos/todos`
- `GET /api/partidos/{codigo}`
- `GET /api/partidos/ping`
