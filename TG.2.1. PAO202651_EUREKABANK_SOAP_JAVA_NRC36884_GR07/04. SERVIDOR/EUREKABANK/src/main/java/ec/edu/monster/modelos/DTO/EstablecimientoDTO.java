package ec.edu.monster.modelos.DTO;

import java.time.LocalDateTime;

/**
 * Establecimiento comercial asociado a una cuenta receptora de EurekaBank.
 */
public class EstablecimientoDTO {

    private String establecimientoId;
    private String establecimientoNombre;
    private String establecimientoRuc;
    private String establecimientoDireccion;
    private String establecimientoTelefono;
    private String establecimientoCorreo;
    private String cuentaReceptoraId;
    private String cuentaReceptoraNumero;
    private String establecimientoEstado;
    private LocalDateTime establecimientoCreadoEn;

    public EstablecimientoDTO() {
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

    public String getEstablecimientoRuc() {
        return establecimientoRuc;
    }

    public void setEstablecimientoRuc(String v) {
        establecimientoRuc = v;
    }

    public String getEstablecimientoDireccion() {
        return establecimientoDireccion;
    }

    public void setEstablecimientoDireccion(String v) {
        establecimientoDireccion = v;
    }

    public String getEstablecimientoTelefono() {
        return establecimientoTelefono;
    }

    public void setEstablecimientoTelefono(String v) {
        establecimientoTelefono = v;
    }

    public String getEstablecimientoCorreo() {
        return establecimientoCorreo;
    }

    public void setEstablecimientoCorreo(String v) {
        establecimientoCorreo = v;
    }

    public String getCuentaReceptoraId() {
        return cuentaReceptoraId;
    }

    public void setCuentaReceptoraId(String v) {
        cuentaReceptoraId = v;
    }

    public String getCuentaReceptoraNumero() {
        return cuentaReceptoraNumero;
    }

    public void setCuentaReceptoraNumero(String v) {
        cuentaReceptoraNumero = v;
    }

    public String getEstablecimientoEstado() {
        return establecimientoEstado;
    }

    public void setEstablecimientoEstado(String v) {
        establecimientoEstado = v;
    }

    public LocalDateTime getEstablecimientoCreadoEn() {
        return establecimientoCreadoEn;
    }

    public void setEstablecimientoCreadoEn(LocalDateTime v) {
        establecimientoCreadoEn = v;
    }
}
