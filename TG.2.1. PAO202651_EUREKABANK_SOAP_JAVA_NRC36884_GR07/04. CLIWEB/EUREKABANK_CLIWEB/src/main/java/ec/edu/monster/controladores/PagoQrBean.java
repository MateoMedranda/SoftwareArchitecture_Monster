package ec.edu.monster.controladores;

import ec.edu.monster.modelos.CuentaVista;
import ec.edu.monster.modelos.PagoQrVista;
import ec.edu.monster.modelos.QrPagoVista;
import ec.edu.monster.servicios.ClienteSoapEureka;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Flujo del pagador: validar un QR, seleccionar cuenta e importe, pagar y
 * mostrar el comprobante devuelto por el servidor.
 */
@Named
@ViewScoped
public class PagoQrBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String PREFIJO_QR = "EUREKABANK|PAY|";

    @Inject
    private SesionBean sesion;

    private transient ClienteSoapEureka rest = new ClienteSoapEureka();

    private List<CuentaVista> cuentas = new ArrayList<>();
    private QrPagoVista qr;
    private PagoQrVista pago;
    private String contenidoQr;
    private String cuentaOrigenId;
    private BigDecimal importe;
    private String claveIdempotencia;
    private String mensaje;
    private boolean mensajeExito;
    private boolean procesando;
    private List<PagoQrVista> historial = new ArrayList<>();

    public void cargarHistorial() {
        try { historial = cliente().pagosQr(sesion.getToken()); } catch (Exception e) { error(e); }
    }
    public void verComprobante(String id) {
        try { pago = cliente().comprobanteQr(sesion.getToken(), id); } catch (Exception e) { error(e); }
    }
    public void anular(String id) {
        try { pago = cliente().anularQr(sesion.getToken(), id); cargarHistorial(); recargarCuentas(); mensaje="Pago anulado correctamente."; mensajeExito=true; } catch (Exception e) { error(e); }
    }
    public List<PagoQrVista> getHistorial() { return historial; }

    public String validarAcceso() {
        return sesion.getActiva() ? null : "/login.xhtml?faces-redirect=true";
    }

    public void cargarCuentas() {
        if (!sesion.getActiva()) {
            return;
        }
        try {
            cuentas = consultarCuentasActivas();
            seleccionarCuentaPorDefecto();
        } catch (Exception e) {
            error(e);
        }
    }

    public void validarQr() {
        String contenido = tokenDe(contenidoQr);
        if (contenido.isBlank()) {
            fallo("Escanea el QR o pega su token antes de continuar.");
            return;
        }
        try {
            QrPagoVista validado = cliente().validarQr(sesion.getToken(), contenido);
            if (validado == null || validado.getQrToken() == null || validado.getQrToken().isBlank()) {
                fallo("El servidor no devolvió un QR válido.");
                return;
            }
            if (!"ACTIVO".equalsIgnoreCase(validado.getEstado())) {
                fallo("El código QR no se encuentra activo.");
                return;
            }
            qr = validado;
            pago = null;
            importe = null;
            claveIdempotencia = UUID.randomUUID().toString();
            seleccionarCuentaPorDefecto();
            mensaje = "QR validado. Revisa el comercio e ingresa el importe.";
            mensajeExito = true;
        } catch (Exception e) {
            qr = null;
            pago = null;
            error(e);
        }
    }

    public void pagar() {
        if (qr == null) {
            fallo("Primero valida el código QR del comercio.");
            return;
        }
        if (cuentaOrigenId == null || cuentaOrigenId.isBlank()) {
            fallo("Selecciona la cuenta desde la que deseas pagar.");
            return;
        }
        if (importe == null || importe.compareTo(BigDecimal.ZERO) <= 0) {
            fallo("El importe debe ser mayor a cero.");
            return;
        }
        if (importe.scale() > 2) {
            fallo("El importe puede tener como máximo dos decimales.");
            return;
        }
        if (claveIdempotencia == null || claveIdempotencia.isBlank()) {
            claveIdempotencia = UUID.randomUUID().toString();
        }

        procesando = true;
        try {
            PagoQrVista resultado = cliente().pagarQr(sesion.getToken(), qr.getQrToken(),
                    cuentaOrigenId, importe, claveIdempotencia);
            if (resultado == null) {
                fallo("El servidor no devolvió el comprobante del pago.");
                return;
            }
            pago = resultado;
            mensaje = "Pago realizado correctamente.";
            mensajeExito = true;
            qr = null;
            contenidoQr = null;
            importe = null;
            recargarCuentas();
        } catch (Exception e) {
            pago = null;
            error(e);
        } finally {
            procesando = false;
        }
    }

    public void nuevoPago() {
        qr = null;
        pago = null;
        contenidoQr = null;
        importe = null;
        claveIdempotencia = null;
        mensaje = null;
        mensajeExito = false;
        procesando = false;
        recargarCuentas();
    }

    private List<CuentaVista> consultarCuentasActivas() throws Exception {
        List<CuentaVista> activas = new ArrayList<>();
        for (CuentaVista cuenta : cliente().cuentas(sesion.getToken())) {
            if ("ACTIVA".equalsIgnoreCase(cuenta.getEstado())) {
                activas.add(cuenta);
            }
        }
        try {
            Map<String, String> estados = cliente().disponibilidades(sesion.getToken());
            for (CuentaVista cuenta : activas) {
                cuenta.setDisponibilidad(estados.get(cuenta.getId()));
            }
        } catch (Exception ignored) {
            // La disponibilidad es informativa; no impide continuar con el pago.
        }
        return activas;
    }

    private void recargarCuentas() {
        if (!sesion.getActiva()) {
            return;
        }
        try {
            cuentas = consultarCuentasActivas();
            seleccionarCuentaPorDefecto();
        } catch (Exception ignored) {
            // El comprobante ya fue confirmado; no se reemplaza por un error de recarga.
        }
    }

    private void seleccionarCuentaPorDefecto() {
        if (cuentas.isEmpty()) {
            cuentaOrigenId = null;
            return;
        }
        boolean existe = false;
        for (CuentaVista cuenta : cuentas) {
            if (cuenta.getId().equals(cuentaOrigenId)) {
                existe = true;
                break;
            }
        }
        if (!existe) {
            cuentaOrigenId = cuentas.get(0).getId();
        }
    }

    private String tokenDe(String contenido) {
        if (contenido == null) {
            return "";
        }
        String valor = contenido.trim();
        if (valor.regionMatches(true, 0, PREFIJO_QR, 0, PREFIJO_QR.length())) {
            return valor.substring(PREFIJO_QR.length()).trim();
        }
        return valor;
    }

    private void fallo(String texto) {
        mensaje = texto;
        mensajeExito = false;
    }

    private void error(Exception e) {
        String texto = e.getMessage() == null ? "" : e.getMessage().replaceAll("(?s)<[^>]*>", "").trim();
        mensaje = texto.isBlank() ? "No se pudo completar el pago." : texto;
        mensajeExito = false;
    }

    private ClienteSoapEureka cliente() {
        if (rest == null) {
            rest = new ClienteSoapEureka();
        }
        return rest;
    }

    public List<CuentaVista> getCuentas() {
        return cuentas;
    }

    public QrPagoVista getQr() {
        return qr;
    }

    public PagoQrVista getPago() {
        return pago;
    }

    public CuentaVista getCuentaOrigenSeleccionada() {
        for (CuentaVista cuenta : cuentas) {
            if (cuenta.getId().equals(cuentaOrigenId)) {
                return cuenta;
            }
        }
        return null;
    }

    public String getContenidoQr() {
        return contenidoQr;
    }

    public void setContenidoQr(String v) {
        contenidoQr = v;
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

    public String getMensaje() {
        return mensaje;
    }

    public boolean isMensajeExito() {
        return mensajeExito;
    }

    public boolean isProcesando() {
        return procesando;
    }
}
