package ec.edu.monster.ticketprem.web.dto;

import java.util.List;

public record CrearPagoQrCheckoutRequest(String clienteCedula, List<String> asientos) { }
