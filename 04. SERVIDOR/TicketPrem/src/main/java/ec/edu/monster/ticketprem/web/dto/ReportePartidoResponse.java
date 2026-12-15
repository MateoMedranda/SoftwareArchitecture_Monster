package ec.edu.monster.ticketprem.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record ReportePartidoResponse(
        String partidoCodigo,
        String equipoLocal,
        String equipoVisitante,
        long totalVendidos,
        BigDecimal totalRecaudado,
        List<ReporteLocalidadResponse> localidades
) {
}
