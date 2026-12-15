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
@Table(name = "PagosQR")
@Getter
@Setter
@NoArgsConstructor
public class PagoQr {
    @Id
    @Column(name = "Id", length = 36, nullable = false)
    private String id;

    @Column(name = "FacturaNumero", length = 40, nullable = false)
    private String facturaNumero;

    @Column(name = "Importe", precision = 18, scale = 2, nullable = false)
    private BigDecimal importe;

    @Column(name = "Moneda", length = 3, nullable = false)
    private String moneda;

    @Column(name = "Estado", length = 20, nullable = false)
    private String estado;

    @Column(name = "Payload", columnDefinition = "TEXT", nullable = false)
    private String payload;

    @Column(name = "FechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "FechaExpiracion", nullable = false)
    private LocalDateTime fechaExpiracion;

    @Column(name = "FechaConfirmacion")
    private LocalDateTime fechaConfirmacion;
}
