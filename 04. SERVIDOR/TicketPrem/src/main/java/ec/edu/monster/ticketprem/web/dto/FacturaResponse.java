package ec.edu.monster.ticketprem.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record FacturaResponse(
        String numero,
        LocalDateTime fecha,
        String clienteCedula,
        String metodoPago,
        BigDecimal subtotal,
        BigDecimal descuento,
        BigDecimal iva,
        BigDecimal total,
        List<DetalleFacturaResponse> detalles,
        CreditoResponse credito
) {
}
