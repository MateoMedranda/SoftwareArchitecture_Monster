package ec.edu.monster.fedfutbol.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "LocalidadesPartido")
@Getter
@Setter
@NoArgsConstructor
public class LocalidadPartido {

    @Id
    @Column(name = "Codigo", length = 80, nullable = false)
    private String codigo;

    @Column(name = "Descripcion", length = 100, nullable = false)
    private String descripcion;

    @Column(name = "PartidoCodigo", length = 50, nullable = false)
    private String partidoCodigo;

    @Column(name = "Capacidad", nullable = false)
    private Integer capacidad;

    @Column(name = "Disponibilidad", nullable = false)
    private Integer disponibilidad;

    @Column(name = "PrecioBase", precision = 18, scale = 2, nullable = false)
    private BigDecimal precioBase;
}
