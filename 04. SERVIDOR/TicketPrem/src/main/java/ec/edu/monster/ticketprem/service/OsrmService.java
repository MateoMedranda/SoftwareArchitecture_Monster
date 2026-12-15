package ec.edu.monster.ticketprem.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.monster.ticketprem.dao.EstadioDao;
import ec.edu.monster.ticketprem.exception.ResourceNotFoundException;
import ec.edu.monster.ticketprem.model.Estadio;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.MediaType;

import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class OsrmService {
    private static final ObjectMapper JSON = new ObjectMapper();

    public record Route(String estadioCodigo, String estadio, String direccion,
                        double origenLat, double origenLon,
                        double destinoLat, double destinoLon, double distanciaMetros,
                        double duracionSegundos, JsonNode geometria, JsonNode pasos,
                        String fuente) { }

    @Inject EstadioDao estadioDao;

    public Route ruta(String codigo, double originLat, double originLon) {
        checkCoordinates(originLat, originLon);
        Estadio stadium = estadioDao.findById(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("Estadio no encontrado: " + codigo));
        if (stadium.getLatitud() == null || stadium.getLongitud() == null) {
            throw new IllegalStateException("El estadio no tiene coordenadas; actualízalo antes de solicitar la ruta.");
        }
        checkCoordinates(stadium.getLatitud(), stadium.getLongitud());
        String root = setting("OSRM_BASE_URL", "https://router.project-osrm.org")
                .replaceAll("/$", "");
        String path = "/route/v1/driving/" + originLon + "," + originLat + ";"
                + stadium.getLongitud() + "," + stadium.getLatitud();
        try (Client client = ClientBuilder.newBuilder().connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS).build()) {
            String body = client.target(root + path).queryParam("overview", "full")
                    .queryParam("geometries", "geojson").queryParam("steps", "true")
                    .request(MediaType.APPLICATION_JSON_TYPE).get(String.class);
            JsonNode response = JSON.readTree(body);
            if (!"Ok".equals(response.path("code").asText()) || response.path("routes").isEmpty()) {
                throw new IllegalStateException("OSRM no encontró una ruta para estas coordenadas.");
            }
            JsonNode first = response.path("routes").get(0);
            return new Route(stadium.getCodigo(), stadium.getNombre(), stadium.getDireccion(), originLat, originLon,
                    stadium.getLatitud(), stadium.getLongitud(), first.path("distance").asDouble(),
                    first.path("duration").asDouble(), first.path("geometry"),
                    first.path("legs").path(0).path("steps"), "OSRM / OpenStreetMap");
        } catch (RuntimeException ex) {
            throw new IllegalStateException("No fue posible calcular la ruta con OSRM: " + ex.getMessage(), ex);
        } catch (Exception ex) {
            throw new IllegalStateException("No fue posible leer la respuesta de OSRM.", ex);
        }
    }

    private static void checkCoordinates(double lat, double lon) {
        if (!Double.isFinite(lat) || !Double.isFinite(lon) || lat < -90 || lat > 90 || lon < -180 || lon > 180) {
            throw new IllegalArgumentException("Coordenadas inválidas. Latitud: -90..90, longitud: -180..180.");
        }
    }

    private static String setting(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
