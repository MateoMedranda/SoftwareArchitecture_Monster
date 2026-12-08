package ec.edu.monster.modelos.DTO;

import java.time.LocalDateTime;

/**
 * Codigo QR asociado a un establecimiento. El contenido publico nunca incluye
 * datos bancarios: solo EUREKABANK|PAY|&lt;token&gt;.
 */
public class CodigoQRDTO {

    private String qrId;
    private String establecimientoId;
    private String establecimientoNombre;
    private String cuentaReceptoraEnmascarada;
    private String qrToken;
    private String qrEstado;
    private LocalDateTime qrCreadoEn;
    private LocalDateTime qrExpiraEn;
    private String contenido;

    public CodigoQRDTO() {
    }

    public String getQrId() {
        return qrId;
    }

    public void setQrId(String v) {
        qrId = v;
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

    public String getCuentaReceptoraEnmascarada() {
        return cuentaReceptoraEnmascarada;
    }

    public void setCuentaReceptoraEnmascarada(String v) {
        cuentaReceptoraEnmascarada = v;
    }

    public String getQrToken() {
        return qrToken;
    }

    public void setQrToken(String v) {
        qrToken = v;
    }

    public String getQrEstado() {
        return qrEstado;
    }

    public void setQrEstado(String v) {
        qrEstado = v;
    }

    public LocalDateTime getQrCreadoEn() {
        return qrCreadoEn;
    }

    public void setQrCreadoEn(LocalDateTime v) {
        qrCreadoEn = v;
    }

    public LocalDateTime getQrExpiraEn() {
        return qrExpiraEn;
    }

    public void setQrExpiraEn(LocalDateTime v) {
        qrExpiraEn = v;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String v) {
        contenido = v;
    }
}
