package ec.edu.monster.modelos.DTO;

import java.math.BigDecimal;

/** Resultado de una conversión monetaria consultada a Frankfurter. */
public class ConversionDTO {

    private BigDecimal importe;
    private String origen;
    private String destino;
    private BigDecimal tasa;
    private BigDecimal resultado;
    private String fecha;

    public ConversionDTO() { }

    public ConversionDTO(BigDecimal importe, String origen, String destino,
            BigDecimal tasa, BigDecimal resultado, String fecha) {
        this.importe = importe;
        this.origen = origen;
        this.destino = destino;
        this.tasa = tasa;
        this.resultado = resultado;
        this.fecha = fecha;
    }

    public BigDecimal getImporte() { return importe; }
    public void setImporte(BigDecimal importe) { this.importe = importe; }
    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }
    public BigDecimal getTasa() { return tasa; }
    public void setTasa(BigDecimal tasa) { this.tasa = tasa; }
    public BigDecimal getResultado() { return resultado; }
    public void setResultado(BigDecimal resultado) { this.resultado = resultado; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
}
