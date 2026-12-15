package ec.edu.monster.ticketprem.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoQrResponse(
        String id,
        String facturaNumero,
        BigDecimal importe,
        String moneda,
        String estado,
        String payload,
        String qrDataUri,
        LocalDateTime fechaExpiracion,
        boolean modoDemo
) { }
