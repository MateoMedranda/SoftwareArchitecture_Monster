package ec.edu.monster.ticketprem.web.dto;

import java.math.BigDecimal;

public record ReporteLocalidadResponse(
        String localidadCodigo,
        String localidad,
        long vendidos,
        BigDecimal total
) {
}
