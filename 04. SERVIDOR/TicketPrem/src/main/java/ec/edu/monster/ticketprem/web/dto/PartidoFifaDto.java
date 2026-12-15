package ec.edu.monster.ticketprem.web.dto;

import java.time.LocalDateTime;

public record PartidoFifaDto(
        String codigo,
        String equipoLocal,
        String equipoVisitante,
        LocalDateTime fechaHora,
        String estadioCodigo
) {
}
