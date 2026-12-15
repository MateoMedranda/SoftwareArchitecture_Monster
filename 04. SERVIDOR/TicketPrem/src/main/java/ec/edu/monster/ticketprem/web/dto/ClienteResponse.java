package ec.edu.monster.ticketprem.web.dto;

import java.time.LocalDateTime;

public record ClienteResponse(
        String cedula,
        String nombre,
        String apellido,
        LocalDateTime fechaNacimiento,
        String genero,
        String telefono,
        String email,
        String rol
) {
}
