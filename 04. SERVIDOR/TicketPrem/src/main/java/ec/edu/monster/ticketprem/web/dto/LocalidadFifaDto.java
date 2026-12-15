package ec.edu.monster.ticketprem.web.dto;

import java.math.BigDecimal;

public record LocalidadFifaDto(
        String codigo,
        String descripcion,
        String partidoCodigo,
        Integer capacidad,
        Integer disponibilidad,
        BigDecimal precioBase
) {
}
