package ec.edu.monster.recursos;

import java.math.BigDecimal;

/**
 * Cuerpo JSON para procesar un pago QR.
 */
public class SolicitudPagoQR {

    private String token;
    private String cuentaOrigenId;
    private BigDecimal importe;
    private String claveIdempotencia;

    public String getToken() {
        return token;
    }

    public void setToken(String v) {
        token = v;
    }

    public String getCuentaOrigenId() {
        return cuentaOrigenId;
    }

    public void setCuentaOrigenId(String v) {
        cuentaOrigenId = v;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public void setImporte(BigDecimal v) {
        importe = v;
    }

    public String getClaveIdempotencia() {
        return claveIdempotencia;
    }

    public void setClaveIdempotencia(String v) {
        claveIdempotencia = v;
    }
}
