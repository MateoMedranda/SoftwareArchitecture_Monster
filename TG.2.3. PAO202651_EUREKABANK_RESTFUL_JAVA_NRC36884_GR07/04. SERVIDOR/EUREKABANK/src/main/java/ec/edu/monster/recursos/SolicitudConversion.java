package ec.edu.monster.recursos;

import java.math.BigDecimal;

/** Cuerpo JSON para solicitar una conversión de moneda. */
public class SolicitudConversion {

    private BigDecimal importe;
    private String origen;
    private String destino;

    public BigDecimal getImporte() { return importe; }
    public void setImporte(BigDecimal importe) { this.importe = importe; }
    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }
}
