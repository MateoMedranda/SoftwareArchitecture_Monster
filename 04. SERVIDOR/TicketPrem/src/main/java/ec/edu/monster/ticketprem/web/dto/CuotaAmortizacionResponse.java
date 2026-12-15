package ec.edu.monster.ticketprem.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CuotaAmortizacionResponse(
        int numeroCuota,
        LocalDateTime fechaPago,
        BigDecimal cuota,
        BigDecimal interes,
        BigDecimal capital,
        BigDecimal saldo
) {
}
