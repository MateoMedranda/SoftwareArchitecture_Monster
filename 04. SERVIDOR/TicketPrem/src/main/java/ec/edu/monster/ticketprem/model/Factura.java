package ec.edu.monster.ticketprem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Facturas")
@Getter
@Setter
@NoArgsConstructor
public class Factura {

    @Id
    @Column(name = "Numero", length = 40, nullable = false)
    private String numero;

    @Column(name = "Fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "Subtotal", precision = 18, scale = 2, nullable = false)
    private BigDecimal subtotal;

    @Column(name = "Descuento", precision = 18, scale = 2, nullable = false)
    private BigDecimal descuento;

    @Column(name = "Iva", precision = 18, scale = 2, nullable = false)
    private BigDecimal iva;

    @Column(name = "Total", precision = 18, scale = 2, nullable = false)
    private BigDecimal total;

    @Column(name = "MetodoPago", length = 30)
    private String metodoPago;

    @Column(name = "ClienteCedula", length = 20, nullable = false)
    private String clienteCedula;
}
