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
@Table(name = "Partidos")
@Getter
@Setter
@NoArgsConstructor
public class Partido {

    @Id
    @Column(name = "Codigo", length = 30, nullable = false)
    private String codigo;

    @Column(name = "EquipoLocal", length = 100, nullable = false)
    private String equipoLocal;

    @Column(name = "EquipoVisitante", length = 100, nullable = false)
    private String equipoVisitante;

    @Column(name = "FechaHora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(name = "EstadioCodigo", length = 10, nullable = false)
    private String estadioCodigo;
}
