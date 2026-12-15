package ec.edu.monster.ticketprem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "Localidades")
@Getter
@Setter
@NoArgsConstructor
public class Localidad {

    @Id
    @Column(name = "Codigo", length = 30, nullable = false)
    private String codigo;

    @Column(name = "Descripcion", length = 100)
    private String descripcion;

    @Column(name = "Capacidad", nullable = false)
    private Integer capacidad;

    @Column(name = "PrecioBase", precision = 18, scale = 2, nullable = false)
    private BigDecimal precioBase;

    @Column(name = "EstadioCodigo", length = 10, nullable = false)
    private String estadioCodigo;
}
