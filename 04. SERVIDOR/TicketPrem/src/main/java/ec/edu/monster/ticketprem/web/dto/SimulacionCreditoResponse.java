package ec.edu.monster.ticketprem.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record SimulacionCreditoResponse(
        BigDecimal monto,
        int plazoMeses,
        BigDecimal tasaAnual,
        BigDecimal tasaMensual,
        BigDecimal cuotaFija,
        BigDecimal totalIntereses,
        BigDecimal totalPagar,
        List<CuotaAmortizacionResponse> tablaAmortizacion
) {
}
