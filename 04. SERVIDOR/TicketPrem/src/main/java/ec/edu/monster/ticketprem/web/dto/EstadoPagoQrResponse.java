package ec.edu.monster.ticketprem.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EstadoPagoQrResponse(String id, String facturaNumero, BigDecimal importe,
                                   String moneda, String estado, LocalDateTime fechaExpiracion,
                                   LocalDateTime fechaConfirmacion) { }
