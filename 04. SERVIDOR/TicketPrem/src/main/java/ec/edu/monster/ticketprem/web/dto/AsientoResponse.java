package ec.edu.monster.ticketprem.web.dto;

import java.math.BigDecimal;

public record AsientoResponse(
        String codigo,
        String fila,
        Integer numero,
        String estado,
        String localidadCodigo,
        String localidad,
        BigDecimal precioBase
) {
}
