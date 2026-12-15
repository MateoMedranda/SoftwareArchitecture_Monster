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
@Table(name = "BancoClientes")
@Getter
@Setter
@NoArgsConstructor
public class BancoCliente {

    @Id
    @Column(name = "Id", length = 36, nullable = false)
    private String id;

    @Column(name = "Cedula", length = 50, nullable = false)
    private String cedula;

    @Column(name = "Nombre", length = 200, nullable = false)
    private String nombre;

    @Column(name = "Apellido", length = 200, nullable = false)
    private String apellido;

    @Column(name = "FechaNacimiento", nullable = false)
    private LocalDateTime fechaNacimiento;

    @Column(name = "Genero", length = 50, nullable = false)
    private String genero;

    @Column(name = "Estado", length = 50, nullable = false)
    private String estado;
}
