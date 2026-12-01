package ec.edu.monster.integraciones;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Cliente HTTP para consultar tasas de referencia de Frankfurter v2. */
public class FrankfurterClient {

    private static final String BASE_URL = "https://api.frankfurter.dev/v2/rate/";
    private final HttpClient cliente = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public Cotizacion obtenerTasa(String origen, String destino) throws Exception {
        URI uri = URI.create(BASE_URL + origen.toLowerCase() + "/" + destino.toLowerCase());
        HttpRequest solicitud = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> respuesta = cliente.send(solicitud,
                HttpResponse.BodyHandlers.ofString());

        if (respuesta.statusCode() != 200) {
            throw new FrankfurterException(respuesta.statusCode());
        }
        try (JsonReader lector = Json.createReader(new StringReader(respuesta.body()))) {
            JsonObject json = lector.readObject();
            if (!json.containsKey("rate") || !json.containsKey("date")) {
                throw new IllegalStateException("Respuesta incompleta de Frankfurter");
            }
            return new Cotizacion(json.getJsonNumber("rate").bigDecimalValue(),
                    json.getString("date"));
        }
    }

    public record Cotizacion(BigDecimal tasa, String fecha) { }

    public static class FrankfurterException extends Exception {
        private final int statusCode;
        public FrankfurterException(int statusCode) {
            super("Frankfurter respondió HTTP " + statusCode);
            this.statusCode = statusCode;
        }
        public int getStatusCode() { return statusCode; }
    }
}
