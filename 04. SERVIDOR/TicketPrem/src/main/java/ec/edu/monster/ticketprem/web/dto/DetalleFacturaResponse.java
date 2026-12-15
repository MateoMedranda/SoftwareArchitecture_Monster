package ec.edu.monster.ticketprem.web.dto;

import java.math.BigDecimal;

public record DetalleFacturaResponse(
        String asientoCodigo,
        String localidadCodigo,
        String localidad,
        BigDecimal precioUnitario
) {
}
