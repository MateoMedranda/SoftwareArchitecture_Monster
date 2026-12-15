package ec.edu.monster.ticketprem.web.dto;

import java.math.BigDecimal;

public record SimulacionCreditoRequest(
        BigDecimal monto,
        Integer plazoMeses
) {
}
