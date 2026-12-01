package ec.edu.monster.modelos;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Datos públicos del QR que el cliente valida antes de pagar.
 */
public final class QrPagoVista implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String qrToken;
    private final String contenido;
    private final String establecimientoNombre;
    private final String cuentaReceptoraEnmascarada;
    private final String estado;
    private final String expiraEn;

    public QrPagoVista(String qrToken, String contenido, String establecimientoNombre,
            String cuentaReceptoraEnmascarada, String estado, String expiraEn) {
        this.qrToken = qrToken;
        this.contenido = contenido;
        this.establecimientoNombre = establecimientoNombre;
        this.cuentaReceptoraEnmascarada = cuentaReceptoraEnmascarada;
        this.estado = estado;
        this.expiraEn = formatear(expiraEn);
    }

    public String getQrToken() {
        return qrToken;
    }

    public String getContenido() {
        return contenido;
    }

    public String getEstablecimientoNombre() {
        return establecimientoNombre;
    }

    public String getCuentaReceptoraEnmascarada() {
        return cuentaReceptoraEnmascarada;
    }

    public String getEstado() {
        return estado;
    }

    public String getExpiraEn() {
        return expiraEn;
    }

    private static String formatear(String valor) {
        if (valor == null || valor.isBlank()) {
            return "Sin fecha de expiración";
        }
        try {
            return LocalDateTime.parse(valor).format(FORMATO);
        } catch (DateTimeParseException e) {
            return valor;
        }
    }
}
