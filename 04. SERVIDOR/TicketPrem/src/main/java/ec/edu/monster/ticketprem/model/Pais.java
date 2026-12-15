package ec.edu.monster.ticketprem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "Paises")
@Getter
@Setter
@NoArgsConstructor
public class Pais {

    @Id
    @Column(name = "Codigo", length = 10, nullable = false)
    private String codigo;

    @Column(name = "Nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "Continente", length = 50)
    private String continente;
}
