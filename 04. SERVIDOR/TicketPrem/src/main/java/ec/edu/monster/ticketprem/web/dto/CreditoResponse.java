package ec.edu.monster.ticketprem.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CreditoResponse(
        Integer codigo,
        String clienteId,
        BigDecimal monto,
        Integer plazoMeses,
        BigDecimal tasaAnual,
        LocalDateTime fechaAprobacion,
        String estado,
        List<CuotaAmortizacionResponse> tablaAmortizacion
) {
}
