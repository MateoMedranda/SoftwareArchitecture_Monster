package ec.edu.monster.ticketprem.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import ec.edu.monster.ticketprem.config.TxService;
import ec.edu.monster.ticketprem.dao.FacturaDao;
import ec.edu.monster.ticketprem.dao.PagoQrDao;
import ec.edu.monster.ticketprem.exception.ResourceNotFoundException;
import ec.edu.monster.ticketprem.model.Factura;
import ec.edu.monster.ticketprem.model.PagoQr;
import ec.edu.monster.ticketprem.web.dto.ConfirmarPagoQrRequest;
import ec.edu.monster.ticketprem.web.dto.CrearPagoQrRequest;
import ec.edu.monster.ticketprem.web.dto.CrearPagoQrCheckoutRequest;
import ec.edu.monster.ticketprem.web.dto.EstadoPagoQrResponse;
import ec.edu.monster.ticketprem.web.dto.FacturaRequest;
import ec.edu.monster.ticketprem.web.dto.PagoQrResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.servlet.http.HttpServletRequest;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import jakarta.inject.Inject;

@ApplicationScoped
public class PagoQrService {
    private static final int QR_SIZE = 320;
    private static final int VALID_MINUTES = 15;

    @Inject FacturaDao facturaDao;
    @Inject PagoQrDao pagoQrDao;
    @Inject TxService tx;
    @Inject FacturacionService facturacionService;
    @Inject HttpServletRequest httpRequest;

    public PagoQrResponse crear(CrearPagoQrRequest request) {
        if (request == null || request.facturaNumero() == null || request.facturaNumero().isBlank()) {
            throw new IllegalArgumentException("facturaNumero es obligatorio.");
        }
        Factura invoice = facturaDao.findById(request.facturaNumero())
                .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada: " + request.facturaNumero()));
        requireInvoiceAccess(invoice.getClienteCedula());
        if (!"QR_PENDIENTE".equals(invoice.getMetodoPago())) {
            throw new IllegalStateException("La factura debe crearse con metodoPago QR para generar el pago.");
        }
        var pending = pagoQrDao.findPendingByInvoice(invoice.getNumero());
        if (pending.isPresent()) {
            PagoQr existing = pending.get();
            if (LocalDateTime.now().isBefore(existing.getFechaExpiracion())) {
                return new PagoQrResponse(existing.getId(), existing.getFacturaNumero(), existing.getImporte(),
                        existing.getMoneda(), existing.getEstado(), existing.getPayload(), toDataUri(existing.getPayload()),
                        existing.getFechaExpiracion(), isDemoMode());
            }
            existing.setEstado("EXPIRADO");
            tx.inTransaction(() -> pagoQrDao.save(existing));
            facturacionService.expirarPagoQr(invoice.getNumero());
            throw new IllegalStateException("La intención QR expiró; vuelve a iniciar la compra.");
        }
        String id = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiry = now.plusMinutes(VALID_MINUTES);
        String merchant = setting("TICKETPREM_QR_MERCHANT_ID", "MONSTER-DEMO");
        String template = System.getenv("TICKETPREM_QR_PAYMENT_URI_TEMPLATE");
        boolean demo = isDemoMode();
        String payload = demo
                ? "ticketpremium://pago?merchant=" + encode(merchant)
                    + "&reference=" + id + "&invoice=" + encode(invoice.getNumero())
                    + "&amount=" + invoice.getTotal().toPlainString() + "&currency=USD"
                : template.trim().replace("{merchant}", encode(merchant))
                    .replace("{reference}", encode(id)).replace("{invoice}", encode(invoice.getNumero()))
                    .replace("{amount}", encode(invoice.getTotal().toPlainString()))
                    .replace("{currency}", "USD");

        PagoQr payment = new PagoQr();
        payment.setId(id);
        payment.setFacturaNumero(invoice.getNumero());
        payment.setImporte(invoice.getTotal());
        payment.setMoneda("USD");
        payment.setEstado("PENDIENTE");
        payment.setPayload(payload);
        payment.setFechaCreacion(now);
        payment.setFechaExpiracion(expiry);
        tx.inTransaction(() -> pagoQrDao.save(payment));
        return new PagoQrResponse(id, invoice.getNumero(), invoice.getTotal(), "USD", "PENDIENTE",
                payload, toDataUri(payload), expiry, demo);
    }

    public PagoQrResponse checkout(CrearPagoQrCheckoutRequest request) {
        if (request == null || request.clienteCedula() == null || request.clienteCedula().isBlank()
                || request.asientos() == null || request.asientos().isEmpty()) {
            throw new IllegalArgumentException("Se requieren clienteCedula y al menos un asiento para iniciar el pago QR.");
        }
        String sessionUser = ec.edu.monster.ticketprem.web.AuthResource.user(httpRequest);
        if (sessionUser == null) throw new jakarta.ws.rs.NotAuthorizedException("Inicia sesión.");
        if (!ec.edu.monster.ticketprem.web.AuthResource.isAdmin(httpRequest)
                && !sessionUser.equals(request.clienteCedula())) {
            throw new jakarta.ws.rs.ForbiddenException("El pago debe pertenecer a la sesión iniciada.");
        }
        var invoice = facturacionService.crearFactura(new FacturaRequest(
                request.clienteCedula(), "QR", request.asientos(), null));
        try {
            return crear(new CrearPagoQrRequest(invoice.numero()));
        } catch (RuntimeException ex) {
            facturacionService.expirarPagoQr(invoice.numero());
            throw ex;
        }
    }

    public EstadoPagoQrResponse estado(String id) {
        PagoQr payment = find(id);
        Factura invoice = facturaDao.findById(payment.getFacturaNumero())
                .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada."));
        requireInvoiceAccess(invoice.getClienteCedula());
        if ("PENDIENTE".equals(payment.getEstado()) && LocalDateTime.now().isAfter(payment.getFechaExpiracion())) {
            payment.setEstado("EXPIRADO");
            tx.inTransaction(() -> pagoQrDao.save(payment));
            facturacionService.expirarPagoQr(payment.getFacturaNumero());
        }
        return response(payment);
    }

    public void expirarPendientes() {
        for (PagoQr payment : pagoQrDao.findExpiredPending(LocalDateTime.now())) {
            payment.setEstado("EXPIRADO");
            tx.inTransaction(() -> pagoQrDao.save(payment));
            facturacionService.expirarPagoQr(payment.getFacturaNumero());
        }
    }

    public java.util.List<EstadoPagoQrResponse> listar() {
        return pagoQrDao.findAllOrdered().stream().map(this::response).toList();
    }

    public EstadoPagoQrResponse confirmar(String id, ConfirmarPagoQrRequest request, String signature) {
        if (request == null || !"PAGADO".equalsIgnoreCase(request.estado())) {
            throw new IllegalArgumentException("El callback solo admite estado PAGADO.");
        }
        String secret = System.getenv("TICKETPREM_QR_WEBHOOK_SECRET");
        if (secret == null || secret.isBlank()) {
            throw new ServiceUnavailableException("El callback QR está deshabilitado: falta configurar el secreto del proveedor.");
        }
        PagoQr payment = find(id);
        if (signature == null || signature.isBlank()) {
            Factura ownedInvoice = facturaDao.findById(payment.getFacturaNumero())
                    .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada."));
            requireInvoiceAccess(ownedInvoice.getClienteCedula());
        }
        String signedText = payment.getId() + "|PAGADO|" + payment.getImporte().toPlainString();
        if (!constantTimeEquals(hmac(signedText, secret), signature)) {
            throw new NotAuthorizedException("Firma de confirmación QR inválida.");
        }
        Factura invoice = facturaDao.findById(payment.getFacturaNumero())
                .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada: " + payment.getFacturaNumero()));
        if (!"QR_PENDIENTE".equals(invoice.getMetodoPago())) {
            throw new IllegalStateException("La factura ya no tiene un pago QR pendiente.");
        }
        if (!"PENDIENTE".equals(payment.getEstado())) {
            throw new IllegalStateException("El pago no está pendiente: " + payment.getEstado());
        }
        if (LocalDateTime.now().isAfter(payment.getFechaExpiracion())) {
            payment.setEstado("EXPIRADO");
            tx.inTransaction(() -> pagoQrDao.save(payment));
            facturacionService.expirarPagoQr(payment.getFacturaNumero());
            throw new IllegalStateException("La intención de pago QR expiró.");
        }
        payment.setEstado("PAGADO");
        payment.setFechaConfirmacion(LocalDateTime.now());
        tx.inTransaction(() -> pagoQrDao.save(payment));
        facturacionService.confirmarPagoQr(payment.getFacturaNumero());
        return response(payment);
    }

    private PagoQr find(String id) {
        return pagoQrDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pago QR no encontrado: " + id));
    }

    private void requireInvoiceAccess(String cedula) {
        String user = ec.edu.monster.ticketprem.web.AuthResource.user(httpRequest);
        if (user == null) throw new jakarta.ws.rs.NotAuthorizedException("Inicia sesión.");
        if (!ec.edu.monster.ticketprem.web.AuthResource.isAdmin(httpRequest) && !user.equals(cedula)) {
            throw new jakarta.ws.rs.ForbiddenException("Solo puedes consultar tus propios pagos.");
        }
    }

    private EstadoPagoQrResponse response(PagoQr p) {
        return new EstadoPagoQrResponse(p.getId(), p.getFacturaNumero(), p.getImporte(),
                p.getMoneda(), p.getEstado(), p.getFechaExpiracion(), p.getFechaConfirmacion());
    }

    private String toDataUri(String value) {
        try {
            var matrix = new QRCodeWriter().encode(value, BarcodeFormat.QR_CODE, QR_SIZE, QR_SIZE);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", output);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(output.toByteArray());
        } catch (Exception ex) {
            throw new IllegalStateException("No fue posible generar el código QR.", ex);
        }
    }

    private static String hmac(String text, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(text.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("No fue posible verificar la firma QR.", ex);
        }
    }

    private static boolean constantTimeEquals(String expected, String actual) {
        if (expected == null || actual == null) return false;
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.US_ASCII),
                actual.trim().toLowerCase().getBytes(StandardCharsets.US_ASCII));
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String setting(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private static boolean isDemoMode() {
        String template = System.getenv("TICKETPREM_QR_PAYMENT_URI_TEMPLATE");
        String secret = System.getenv("TICKETPREM_QR_WEBHOOK_SECRET");
        return template == null || template.isBlank() || secret == null || secret.isBlank();
    }
}
