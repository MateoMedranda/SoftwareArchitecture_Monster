package ec.edu.monster.modelos.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pago QR confirmado o anulado. Incluye datos de salida para el comprobante.
 */
public class PagoDTO {

    private String pagoId;
    private String pagoReferencia;
    private String usuarioId;
    private String cuentaOrigenId;
    private String cuentaOrigenNumero;
    private String establecimientoId;
    private String establecimientoNombre;
    private String qrId;
    private BigDecimal pagoImporte;
    private String pagoMoneda;
    private String pagoEstado;
    private String pagoClaveIdempotencia;
    private LocalDateTime pagoFechaPago;
    private LocalDateTime pagoCreadoEn;
    private BigDecimal saldoOrigenPosterior;

    public PagoDTO() {
    }

    public String getPagoId() {
        return pagoId;
    }

    public void setPagoId(String v) {
        pagoId = v;
    }

    public String getPagoReferencia() {
        return pagoReferencia;
    }

    public void setPagoReferencia(String v) {
        pagoReferencia = v;
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(String v) {
        usuarioId = v;
    }

    public String getCuentaOrigenId() {
        return cuentaOrigenId;
    }

    public void setCuentaOrigenId(String v) {
        cuentaOrigenId = v;
    }

    public String getCuentaOrigenNumero() {
        return cuentaOrigenNumero;
    }

    public void setCuentaOrigenNumero(String v) {
        cuentaOrigenNumero = v;
    }

    public String getEstablecimientoId() {
        return establecimientoId;
    }

    public void setEstablecimientoId(String v) {
        establecimientoId = v;
    }

    public String getEstablecimientoNombre() {
        return establecimientoNombre;
    }

    public void setEstablecimientoNombre(String v) {
        establecimientoNombre = v;
    }

    public String getQrId() {
        return qrId;
    }

    public void setQrId(String v) {
        qrId = v;
    }

    public BigDecimal getPagoImporte() {
        return pagoImporte;
    }

    public void setPagoImporte(BigDecimal v) {
        pagoImporte = v;
    }

    public String getPagoMoneda() {
        return pagoMoneda;
    }

    public void setPagoMoneda(String v) {
        pagoMoneda = v;
    }

    public String getPagoEstado() {
        return pagoEstado;
    }

    public void setPagoEstado(String v) {
        pagoEstado = v;
    }

    public String getPagoClaveIdempotencia() {
        return pagoClaveIdempotencia;
    }

    public void setPagoClaveIdempotencia(String v) {
        pagoClaveIdempotencia = v;
    }

    public LocalDateTime getPagoFechaPago() {
        return pagoFechaPago;
    }

    public void setPagoFechaPago(LocalDateTime v) {
        pagoFechaPago = v;
    }

    public LocalDateTime getPagoCreadoEn() {
        return pagoCreadoEn;
    }

    public void setPagoCreadoEn(LocalDateTime v) {
        pagoCreadoEn = v;
    }

    public BigDecimal getSaldoOrigenPosterior() {
        return saldoOrigenPosterior;
    }

    public void setSaldoOrigenPosterior(BigDecimal v) {
        saldoOrigenPosterior = v;
    }
}
