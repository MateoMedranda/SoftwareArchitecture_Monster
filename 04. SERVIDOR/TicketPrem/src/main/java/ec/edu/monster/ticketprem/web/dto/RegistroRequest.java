package ec.edu.monster.ticketprem.web.dto;

import java.time.LocalDate;

public record RegistroRequest(String cedula, String nombre, String apellido,
                              LocalDate fechaNacimiento, String genero,
                              String telefono, String email, String password) { }
