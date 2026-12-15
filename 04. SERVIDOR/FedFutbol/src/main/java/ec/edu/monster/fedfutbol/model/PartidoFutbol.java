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
@Table(name = "PartidosFutbol")
@Getter
@Setter
@NoArgsConstructor
public class PartidoFutbol {

    @Id
    @Column(name = "Codigo", length = 50, nullable = false)
    private String codigo;

    @Column(name = "EquipoLocal", length = 100, nullable = false)
    private String equipoLocal;

    @Column(name = "EquipoVisitante", length = 100, nullable = false)
    private String equipoVisitante;

    @Column(name = "FechaHora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(name = "EstadioCodigo", length = 50, nullable = false)
    private String estadioCodigo;
}
