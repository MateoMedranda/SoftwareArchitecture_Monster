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

@Entity
@Table(name = "DetallesFactura")
@Getter
@Setter
@NoArgsConstructor
public class DetalleFactura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id", nullable = false)
    private Integer id;

    @Column(name = "FacturaNumero", length = 40, nullable = false)
    private String facturaNumero;

    @Column(name = "AsientoCodigo", length = 80, nullable = false)
    private String asientoCodigo;

    @Column(name = "PrecioUnitario", precision = 18, scale = 2, nullable = false)
    private BigDecimal precioUnitario;
}
