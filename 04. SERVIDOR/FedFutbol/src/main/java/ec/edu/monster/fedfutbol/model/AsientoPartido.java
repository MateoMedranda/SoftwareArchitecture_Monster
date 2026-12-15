package ec.edu.monster.fedfutbol.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "AsientosPartido")
@Getter
@Setter
@NoArgsConstructor
public class AsientoPartido {

    @Id
    @Column(name = "CodigoAsiento", length = 120, nullable = false)
    private String codigoAsiento;

    @Column(name = "Fila", length = 10, nullable = false)
    private String fila;

    @Column(name = "Numero", nullable = false)
    private Integer numero;

    @Column(name = "Estado", length = 20, nullable = false)
    private String estado;

    @Column(name = "TimestampReserva")
    private LocalDateTime timestampReserva;

    @Column(name = "LocalidadPartidoCodigo", length = 80, nullable = false)
    private String localidadPartidoCodigo;
}
