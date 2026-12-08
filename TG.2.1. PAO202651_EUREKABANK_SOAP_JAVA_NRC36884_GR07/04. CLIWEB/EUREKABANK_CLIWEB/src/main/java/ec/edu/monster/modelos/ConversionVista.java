package ec.edu.monster.modelos;

import java.math.BigDecimal;

/** Datos de conversión presentados por el panel web. */
public class ConversionVista implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private final BigDecimal importe, tasa, resultado;
    private final String origen, destino, fecha;

    public ConversionVista(BigDecimal importe, String origen, String destino,
            BigDecimal tasa, BigDecimal resultado, String fecha) {
        this.importe = importe;
        this.origen = origen;
        this.destino = destino;
        this.tasa = tasa;
        this.resultado = resultado;
        this.fecha = fecha;
    }

    public BigDecimal getImporte() { return importe; }
    public BigDecimal getTasa() { return tasa; }
    public BigDecimal getResultado() { return resultado; }
    public String getOrigen() { return origen; }
    public String getDestino() { return destino; }
    public String getFecha() { return fecha; }
}
