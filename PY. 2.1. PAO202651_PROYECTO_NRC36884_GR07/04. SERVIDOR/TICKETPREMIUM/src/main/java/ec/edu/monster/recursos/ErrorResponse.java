package ec.edu.monster.recursos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "Error", description = "Respuesta de error uniforme de la API")
public record ErrorResponse(
        @Schema(description = "Mensaje de error legible", example = "Credenciales incorrectas.") String error) {
}
