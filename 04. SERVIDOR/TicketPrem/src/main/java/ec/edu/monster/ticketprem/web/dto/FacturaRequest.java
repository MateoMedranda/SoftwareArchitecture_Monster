package ec.edu.monster.ticketprem.web.dto;

import java.util.List;

public record FacturaRequest(
        String clienteCedula,
        String metodoPago,
        List<String> asientos,
        Integer plazoMeses
) {
}
