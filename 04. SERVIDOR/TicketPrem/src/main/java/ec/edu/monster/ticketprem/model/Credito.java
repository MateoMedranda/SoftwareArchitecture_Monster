package ec.edu.monster.ticketprem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Creditos")
@Getter
@Setter
@NoArgsConstructor
public class Credito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Codigo", nullable = false)
    private Integer codigo;

    @Column(name = "ClienteId", length = 36, nullable = false)
    private String clienteId;

    @Column(name = "Monto", precision = 18, scale = 2, nullable = false)
    private BigDecimal monto;

    @Column(name = "PlazoMeses", nullable = false)
    private Integer plazoMeses;

    @Column(name = "TasaAnual", precision = 18, scale = 2, nullable = false)
    private BigDecimal tasaAnual;

    @Column(name = "FechaAprobacion", nullable = false)
    private LocalDateTime fechaAprobacion;

    @Column(name = "Estado", length = 50, nullable = false)
    private String estado;
}
