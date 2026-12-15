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
@Table(name = "Asientos")
@Getter
@Setter
@NoArgsConstructor
public class Asiento {

    @Id
    @Column(name = "Codigo", length = 80, nullable = false)
    private String codigo;

    @Column(name = "Fila", length = 5)
    private String fila;

    @Column(name = "Numero", nullable = false)
    private Integer numero;

    @Column(name = "Estado", length = 20)
    private String estado;

    @Column(name = "TimestampReserva")
    private LocalDateTime timestampReserva;

    @Column(name = "LocalidadCodigo", length = 30, nullable = false)
    private String localidadCodigo;

    @Column(name = "PartidoCodigo", length = 30, nullable = false)
    private String partidoCodigo;
}
