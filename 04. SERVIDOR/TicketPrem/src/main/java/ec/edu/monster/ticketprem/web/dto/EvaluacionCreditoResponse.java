package ec.edu.monster.ticketprem.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record EvaluacionCreditoResponse(
        String cedula,
        boolean sujetoCredito,
        BigDecimal montoMaximoAprobado,
        BigDecimal saldoTotalCuentas,
        BigDecimal deudaVigente,
        int edad,
        String estadoClienteBanco,
        List<String> observaciones
) {
}
