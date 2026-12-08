package ec.edu.monster.servicios;

import org.json.JSONArray;
import org.json.JSONObject;
import java.net.URLEncoder;

/** Funciones del taller. Las solicitudes se ejecutan fuera del hilo de UI. */
public final class ClienteMashup {
    public Object consultar(String op, String token, JSONObject p) throws Exception {
        String method = "POST", url;
        switch (op) {
            case "convertir": url = "/conversion"; break;
            case "listarAgencias": method = "GET"; url = "/agencias"; break;
            case "validarQR": method = "GET"; url = "/qr/validar/" + path(p.getString("contenido")); break;
            case "pagarQR": url = "/qr/pagos"; p.put("token", p.getString("contenido")); p.remove("contenido"); break;
            case "historialPagosQR": method = "GET"; url = "/qr/pagos"; break;
            case "comprobantePagoQR": method = "GET"; url = "/qr/pagos/" + path(p.getString("pagoId")); break;
            case "anularPagoQR": url = "/qr/pagos/" + path(p.getString("pagoId")) + "/anular"; break;
            case "listarEstablecimientos": method = "GET"; url = "/qr/establecimientos"; break;
            case "registrarEstablecimiento": url = "/qr/establecimientos"; break;
            case "generarQR": url = "/qr/establecimientos/" + path(p.getString("establecimientoId")) + "/codigos?diasVigencia=30"; break;
            case "listarCodigosQR": method = "GET"; url = "/qr/establecimientos/" + path(p.getString("establecimientoId")) + "/codigos"; break;
            default: throw new IllegalArgumentException("Operación desconocida.");
        }
        String result = ClienteRestEureka.call(method, url, token, "POST".equals(method) ? p.toString() : null);
        return result.trim().startsWith("[") ? new JSONArray(result) : new JSONObject(result);
    }
    private String path(String value) throws Exception { return URLEncoder.encode(value, "UTF-8"); }
}
