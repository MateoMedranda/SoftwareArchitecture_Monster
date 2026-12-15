package ec.edu.monster.ticketprem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "Estadios")
@Getter
@Setter
@NoArgsConstructor
public class Estadio {

    @Id
    @Column(name = "Codigo", length = 10, nullable = false)
    private String codigo;

    @Column(name = "Nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "Ciudad", length = 100)
    private String ciudad;

    @Column(name = "Direccion", length = 200)
    private String direccion;

    @Column(name = "CapacidadTotal", nullable = false)
    private Integer capacidadTotal;

    @Column(name = "PaisCodigo", length = 10, nullable = false)
    private String paisCodigo;

    @Column(name = "Latitud")
    private Double latitud;

    @Column(name = "Longitud")
    private Double longitud;
}
