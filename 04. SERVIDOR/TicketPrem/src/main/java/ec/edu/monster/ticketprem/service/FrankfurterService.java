package ec.edu.monster.ticketprem.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.MediaType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Locale;
import java.util.regex.Pattern;

@ApplicationScoped
public class FrankfurterService {
    private static final Pattern ISO_CURRENCY = Pattern.compile("[A-Z]{3}");
    private static final ObjectMapper JSON = new ObjectMapper();

    public record Conversion(String base, String quote, BigDecimal importe,
                             BigDecimal tasa, BigDecimal convertido, String fecha,
                             String fuente, boolean referencial) { }

    public Conversion convertir(BigDecimal amount, String base, String quote) {
        if (amount == null || amount.signum() <= 0 || amount.scale() > 2) {
            throw new IllegalArgumentException("El monto debe ser positivo y tener máximo dos decimales.");
        }
        String from = currency(base);
        String to = currency(quote);
        if (from.equals(to)) {
            return new Conversion(from, to, amount.setScale(2, RoundingMode.HALF_UP),
                    BigDecimal.ONE, amount.setScale(2, RoundingMode.HALF_UP),
                    LocalDate.now().toString(), "TicketPrem", true);
        }

        String root = setting("FRANKFURTER_BASE_URL", "https://api.frankfurter.dev/v2")
                .replaceAll("/$", "");
        try (Client client = ClientBuilder.newBuilder().connectTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(8, java.util.concurrent.TimeUnit.SECONDS).build()) {
            String body = client.target(root).path("rate").path(from.toLowerCase(Locale.ROOT))
                    .path(to.toLowerCase(Locale.ROOT)).request(MediaType.APPLICATION_JSON_TYPE)
                    .get(String.class);
            JsonNode response = JSON.readTree(body);
            BigDecimal rate = response.path("rate").decimalValue();
            if (rate.signum() <= 0 || response.path("date").isMissingNode()) {
                throw new IllegalStateException("Frankfurter devolvió una cotización inválida.");
            }
            return new Conversion(from, to, amount.setScale(2, RoundingMode.HALF_UP), rate,
                    amount.multiply(rate).setScale(2, RoundingMode.HALF_UP),
                    response.path("date").asText(), "Frankfurter", true);
        } catch (RuntimeException ex) {
            throw new IllegalStateException("No fue posible consultar Frankfurter: " + ex.getMessage(), ex);
        } catch (Exception ex) {
            throw new IllegalStateException("No fue posible leer la cotización de Frankfurter.", ex);
        }
    }

    private String currency(String code) {
        String value = code == null ? "" : code.trim().toUpperCase(Locale.ROOT);
        if (!ISO_CURRENCY.matcher(value).matches()) {
            throw new IllegalArgumentException("La moneda debe ser un código ISO de tres letras.");
        }
        return value;
    }

    private static String setting(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
