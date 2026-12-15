package ec.edu.monster.ticketprem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "Clientes")
@Getter
@Setter
@NoArgsConstructor
public class Cliente {

    @Id
    @Column(name = "Cedula", length = 20, nullable = false)
    private String cedula;

    @Column(name = "Nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "Apellido", length = 100, nullable = false)
    private String apellido;

    @Column(name = "FechaNacimiento", nullable = false)
    private LocalDateTime fechaNacimiento;

    @Column(name = "Genero", length = 20)
    private String genero;

    @Column(name = "Telefono", length = 20)
    private String telefono;

    @Column(name = "Email", length = 200)
    private String email;

    @Column(name = "PasswordHash", length = 256, nullable = false)
    private String passwordHash;

    @Column(name = "Rol", length = 20, nullable = false)
    private String rol;
}
