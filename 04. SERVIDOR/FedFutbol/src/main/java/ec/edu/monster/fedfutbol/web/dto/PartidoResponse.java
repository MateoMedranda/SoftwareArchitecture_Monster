package ec.edu.monster.fedfutbol.web.dto;

import java.time.LocalDateTime;

public record PartidoResponse(
        String codigo,
        String equipoLocal,
        String equipoVisitante,
        LocalDateTime fechaHora,
        String estadioCodigo
) {
}
