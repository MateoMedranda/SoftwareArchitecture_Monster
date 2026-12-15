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
@Table(name = "Cuentas")
@Getter
@Setter
@NoArgsConstructor
public class Cuenta {

    @Id
    @Column(name = "Numero", length = 50, nullable = false)
    private String numero;

    @Column(name = "ClienteId", length = 36, nullable = false)
    private String clienteId;

    @Column(name = "Tipo", length = 50, nullable = false)
    private String tipo;

    @Column(name = "Saldo", precision = 18, scale = 2, nullable = false)
    private BigDecimal saldo;
}
