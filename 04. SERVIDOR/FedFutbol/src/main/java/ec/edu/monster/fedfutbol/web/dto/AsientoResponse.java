package ec.edu.monster.fedfutbol.web.dto;

public record AsientoResponse(
        String codigoAsiento,
        String fila,
        Integer numero,
        String estado,
        String localidadPartidoCodigo
) {
}
