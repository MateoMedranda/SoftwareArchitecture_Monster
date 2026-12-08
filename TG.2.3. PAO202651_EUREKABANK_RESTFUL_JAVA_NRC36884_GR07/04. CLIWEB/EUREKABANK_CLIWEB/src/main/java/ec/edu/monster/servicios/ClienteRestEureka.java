package ec.edu.monster.servicios;

import ec.edu.monster.configuracion.ConfiguracionRest;
import ec.edu.monster.modelos.*;
import jakarta.json.*;
import java.io.*;
import java.math.*;
import java.net.*;
import java.nio.charset.*;
import java.util.*;

/**
 * Infraestructura HTTP/JSON para los beans JSF.
 */
public final class ClienteRestEureka {

    public record Login(String token, String usuarioId, String nombre, String rol) {}

    public Login login(String u, String p) throws Exception {
        JsonObject x = obj(call("POST", "/auth/login", null, "{\"usuario\":" + q(u) + ",\"contrasenia\":" + q(p) + "}"));
        return new Login(s(x, "token"), s(x, "usuarioId"), s(x, "usuarioNombre"), s(x, "rolNombre"));
    }

    public List<CuentaVista> cuentas(String t) throws Exception {
        List<CuentaVista> r = new ArrayList<>();
        for (JsonValue v : arr(call("GET", "/cuentas", t, null))) {
            r.add(cuenta(v.asJsonObject()));
        }
        return r;
    }

    public ConversionVista convertir(String t, BigDecimal importe, String origen, String destino) throws Exception {
        String body = "{\"importe\":" + importe.toPlainString()
                + ",\"origen\":" + q(origen) + ",\"destino\":" + q(destino) + "}";
        JsonObject x = obj(call("POST", "/conversion", t, body));
        return new ConversionVista(d(x, "importe"), s(x, "origen"), s(x, "destino"),
                d(x, "tasa"), d(x, "resultado"), s(x, "fecha"));
    }

    public Map<String, String> disponibilidades(String t) throws Exception {
        Map<String, String> r = new HashMap<>();
        for (JsonValue v : arr(call("GET", "/cuentas/disponibilidades", t, null))) {
            JsonObject x = v.asJsonObject();
            r.put(s(x, "cuentaId"), s(x, "estado"));
        }
        return r;
    }

    public List<ClienteCuentaVista> clientesParaCuenta(String t) throws Exception {
        List<ClienteCuentaVista> r = new ArrayList<>();
        for (JsonValue v : arr(call("GET", "/cuentas/clientes", t, null))) {
            JsonObject x = v.asJsonObject();
            r.add(new ClienteCuentaVista(s(x, "usuarioId"), s(x, "nombreCompleto"), s(x, "usuario")));
        }
        return r;
    }

    public CuentaVista crearCuentaParaUsuario(String t, String id) throws Exception {
        return cuenta(obj(call("POST", "/cuentas/para-usuario/" + path(id), t, null)));
    }

    public PerfilVista perfil(String t, String id) throws Exception {
        JsonObject u = obj(call("GET", "/usuarios/" + path(id) + "/perfil", t, null)).getJsonObject("usuario");
        return new PerfilVista(s(u, "usuarioNombre") + " " + s(u, "usuarioApellido"), s(u, "usuarioUsuario"), s(u, "usuarioTelefono"));
    }

    public QrPagoVista validarQr(String t, String contenido) throws Exception {
        JsonObject x = obj(call("GET", "/qr/validar/" + path(contenido), t, null));
        return new QrPagoVista(s(x, "qrToken"), s(x, "contenido"), s(x, "establecimientoNombre"),
                s(x, "cuentaReceptoraEnmascarada"), s(x, "qrEstado"), s(x, "qrExpiraEn"));
    }

    public PagoQrVista pagarQr(String t, String qrToken, String cuentaOrigenId,
            BigDecimal importe, String claveIdempotencia) throws Exception {
        String body = "{\"token\":" + q(qrToken)
                + ",\"cuentaOrigenId\":" + q(cuentaOrigenId)
                + ",\"importe\":" + importe
                + ",\"claveIdempotencia\":" + q(claveIdempotencia) + "}";
        JsonObject x = obj(call("POST", "/qr/pagos", t, body));
        return new PagoQrVista(s(x, "pagoId"), s(x, "pagoReferencia"), s(x, "establecimientoNombre"),
                d(x, "pagoImporte"), s(x, "pagoMoneda"), s(x, "pagoEstado"), s(x, "pagoFechaPago"),
                s(x, "cuentaOrigenNumero"), d(x, "saldoOrigenPosterior"));
    }

    public List<MovimientoVista> movimientos(String t, String c) throws Exception {
        List<MovimientoVista> r = new ArrayList<>();
        for (JsonValue v : arr(call("GET", "/transacciones?cuentaId=" + path(c), t, null))) {
            JsonObject x = v.asJsonObject();
            r.add(new MovimientoVista(s(x, "transaccionId"), s(x, "transaccionTipo"), d(x, "transaccionSaldo"), s(x, "transaccionCreadoEn"), s(x, "transaccionCreadoPor")));
        }
        return r;
    }

    public List<PagoQrVista> pagosQr(String token) throws Exception {
        List<PagoQrVista> result = new ArrayList<>();
        for (JsonValue v : arr(call("GET", "/qr/pagos", token, null))) result.add(pago(v.asJsonObject()));
        return result;
    }

    public List<Map<String,String>> gestionQr(String operation, String token, Map<String,String> fields) throws Exception {
        String method="GET", url="/qr/establecimientos";
        JsonObjectBuilder payload=Json.createObjectBuilder(); fields.forEach((key,value)->payload.add(key,value==null?"":value));
        if ("registrarEstablecimiento".equals(operation)) method="POST";
        else if ("generarQR".equals(operation) || "listarCodigosQR".equals(operation)) {
            url += "/" + path(fields.get("establecimientoId")) + "/codigos";
            if ("generarQR".equals(operation)) {method="POST";url+="?diasVigencia=30";}
        }
        String body=call(method,url,token,"POST".equals(method)?payload.build().toString():null);
        List<Map<String,String>> result=new ArrayList<>();
        if(body.stripLeading().startsWith("["))for(JsonValue v:arr(body))result.add(campos(v.asJsonObject()));
        else result.add(campos(obj(body)));
        return result;
    }

    public String imagenQr(String token, String id) throws Exception {
        HttpURLConnection connection=(HttpURLConnection)new URL(ConfiguracionRest.baseUrl()+"/qr/imagen/"+path(id)).openConnection();
        try {
            connection.setConnectTimeout(8000);connection.setReadTimeout(15000);connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("Authorization","Bearer "+token);
            if(connection.getResponseCode()!=200)throw new IOException("No se pudo obtener la imagen QR.");
            try(InputStream in=connection.getInputStream()){return Base64.getEncoder().encodeToString(in.readAllBytes());}
        } finally {connection.disconnect();}
    }

    private static Map<String,String> campos(JsonObject object) {
        Map<String,String> result=new LinkedHashMap<>();
        object.forEach((key,value)->result.put(key,value instanceof JsonString?((JsonString)value).getString():value==JsonValue.NULL?"":value.toString()));
        return result;
    }

    public PagoQrVista comprobanteQr(String token, String id) throws Exception {
        return pago(obj(call("GET", "/qr/pagos/" + path(id), token, null)));
    }

    public PagoQrVista anularQr(String token, String id) throws Exception {
        return pago(obj(call("POST", "/qr/pagos/" + path(id) + "/anular", token, null)));
    }

    private static PagoQrVista pago(JsonObject x) {
        return new PagoQrVista(s(x,"pagoId"),s(x,"pagoReferencia"),s(x,"establecimientoNombre"),d(x,"pagoImporte"),s(x,"pagoMoneda"),s(x,"pagoEstado"),s(x,"pagoFechaPago"),s(x,"cuentaOrigenNumero"),d(x,"saldoOrigenPosterior"));
    }

    public void transferir(String t, String o, String d, BigDecimal m) throws Exception {
        call("POST", "/transacciones/transferencias", t, "{\"cuentaOrigenId\":" + q(o) + ",\"cuentaDestinoId\":" + q(d) + ",\"monto\":" + m + "}");
    }

    public void movimiento(String t, String tipo, String c, BigDecimal m) throws Exception {
        call("POST", "/transacciones/movimientos", t, "{\"tipo\":" + q(tipo) + ",\"cuentaId\":" + q(c) + ",\"monto\":" + m + "}");
    }

    public void reversar(String t, String id) throws Exception {
        call("POST", "/transacciones/" + path(id) + "/reversa", t, null);
    }

    private static String call(String m, String p, String token, String body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(ConfiguracionRest.baseUrl() + p).openConnection();
        try {
        c.setRequestMethod(m);
        c.setInstanceFollowRedirects(false);
        c.setConnectTimeout(8000);
        c.setReadTimeout(30000);
        c.setRequestProperty("Accept", "application/json");
        if (token != null) {
            c.setRequestProperty("Authorization", "Bearer " + token);
        }
        if (body != null) {
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json");
            try (OutputStream o = c.getOutputStream()) {
                o.write(body.getBytes(StandardCharsets.UTF_8));
            }
        }
        int code = c.getResponseCode();
        InputStream i = code >= 400 ? c.getErrorStream() : c.getInputStream();
        String r;
        if (i == null) r = "";
        else try (InputStream input = i) { r = new String(input.readAllBytes(), StandardCharsets.UTF_8); }
        if (code >= 400) {
            String mensaje = "HTTP " + code + " al consultar el servidor. Verifica EUREKABANK_URL y el despliegue de EUREKABANK-RESTFUL.";
            try {
                JsonObject e = obj(r);
                if (!s(e, "mensaje").isBlank()) mensaje = s(e, "codigo") + ": " + s(e, "mensaje");
            } catch (JsonException | IllegalStateException ignored) { /* Payara puede devolver HTML en un 404/503. */ }
            throw new IllegalStateException(mensaje);
        }
        if (code >= 300) throw new IllegalStateException("El servidor redirigio la solicitud (HTTP " + code + "). Revisa EUREKABANK_URL.");
        return r;
        } finally { c.disconnect(); }
    }

    private static JsonObject obj(String x) {
        try (JsonReader r = Json.createReader(new StringReader(x))) {
            return r.readObject();
        }
    }

    private static JsonArray arr(String x) {
        try (JsonReader r = Json.createReader(new StringReader(x))) {
            return r.readArray();
        }
    }

    private static String s(JsonObject x, String k) {
        return x.getString(k, "");
    }

    private static BigDecimal d(JsonObject x, String k) {
        return x.getJsonNumber(k) == null ? BigDecimal.ZERO : x.getJsonNumber(k).bigDecimalValue();
    }

    private static CuentaVista cuenta(JsonObject x) {
        String su = s(x, "sucursalNombre");
        return new CuentaVista(s(x, "cuentaId"), s(x, "cuentaNumero"), d(x, "cuentaSaldo"), s(x, "cuentaEstado"), su.isBlank() ? s(x, "sucursalId") : su);
    }

    private static String path(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static String q(String s) {
        return Json.createValue(s == null ? "" : s).toString();
    }

    public List<CuentaVista> cuentasPropias(String token, String usuarioId) throws Exception {
        JsonObject perfil = obj(call("GET", "/usuarios/" + path(usuarioId) + "/perfil", token, null));
        List<CuentaVista> result = new ArrayList<>();
        JsonArray propias = perfil.getJsonArray("cuentas");
        if (propias != null) for (JsonValue value : propias) result.add(cuenta(value.asJsonObject()));
        return result;
    }

}
