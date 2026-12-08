package ec.edu.monster.modelos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Comprobante devuelto por el servidor al confirmar un pago QR.
 */
public final class PagoQrVista implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String pagoId;
    private final String referencia;
    private final String establecimientoNombre;
    private final BigDecimal importe;
    private final String moneda;
    private final String estado;
    private final String fecha;
    private final String cuentaOrigen;
    private final BigDecimal saldoPosterior;

    public PagoQrVista(String pagoId, String referencia, String establecimientoNombre,
            BigDecimal importe, String moneda, String estado, String fecha,
            String cuentaOrigen, BigDecimal saldoPosterior) {
        this.pagoId = pagoId;
        this.referencia = referencia;
        this.establecimientoNombre = establecimientoNombre;
        this.importe = importe;
        this.moneda = moneda;
        this.estado = estado;
        this.fecha = formatear(fecha);
        this.cuentaOrigen = cuentaOrigen;
        this.saldoPosterior = saldoPosterior;
    }

    public String getPagoId() {
        return pagoId;
    }

    public String getReferencia() {
        return referencia;
    }

    public String getEstablecimientoNombre() {
        return establecimientoNombre;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public String getMoneda() {
        return moneda;
    }

    public String getEstado() {
        return estado;
    }

    public String getFecha() {
        return fecha;
    }

    public String getCuentaOrigen() {
        return cuentaOrigen;
    }

    public BigDecimal getSaldoPosterior() {
        return saldoPosterior;
    }

    private static String formatear(String valor) {
        if (valor == null || valor.isBlank()) {
            return "";
        }
        try {
            return LocalDateTime.parse(valor).format(FORMATO);
        } catch (DateTimeParseException e) {
            return valor;
        }
    }
}
