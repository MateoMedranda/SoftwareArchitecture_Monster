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
@Table(name = "Amortizaciones")
@Getter
@Setter
@NoArgsConstructor
public class Amortizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Codigo", nullable = false)
    private Integer codigo;

    @Column(name = "CreditoCodigo", nullable = false)
    private Integer creditoCodigo;

    @Column(name = "NumeroCuota", nullable = false)
    private Integer numeroCuota;

    @Column(name = "ValorCuota", precision = 18, scale = 2, nullable = false)
    private BigDecimal valorCuota;

    @Column(name = "FechaPago", nullable = false)
    private LocalDateTime fechaPago;
}
