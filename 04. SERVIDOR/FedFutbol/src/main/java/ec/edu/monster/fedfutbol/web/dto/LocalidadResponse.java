package ec.edu.monster.fedfutbol.web.dto;

import java.math.BigDecimal;

public record LocalidadResponse(
        String codigo,
        String descripcion,
        String partidoCodigo,
        Integer capacidad,
        Integer disponibilidad,
        BigDecimal precioBase
) {
}
