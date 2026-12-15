package ec.edu.monster.ticketprem.web.dto;

import java.math.BigDecimal;

public record SolicitudCreditoRequest(
        String cedula,
        BigDecimal monto,
        Integer plazoMeses
) {
}
