package ec.edu.monster.ticketprem.service;

import ec.edu.monster.ticketprem.config.JacksonConfig;
import ec.edu.monster.ticketprem.web.dto.LocalidadFifaDto;
import ec.edu.monster.ticketprem.web.dto.PartidoFifaDto;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class FifaClient {

    private static final Logger LOG = Logger.getLogger(FifaClient.class.getName());

    private final Client client;
    private final String baseUrl;

    public FifaClient() {
        this.client = ClientBuilder.newClient().register(new JacksonConfig());
        this.baseUrl = resolveBaseUrl();
    }

    public List<PartidoFifaDto> listarPartidos() {
        return client.target(baseUrl)
                .path("/api/partidos")
                .request(MediaType.APPLICATION_JSON)
                .get(new GenericType<List<PartidoFifaDto>>() {
                });
    }

    public List<LocalidadFifaDto> listarLocalidades(String partidoCodigo) {
        return client.target(baseUrl)
                .path("/api/partidos/{codigo}/localidades")
                .resolveTemplate("codigo", partidoCodigo)
                .request(MediaType.APPLICATION_JSON)
                .get(new GenericType<List<LocalidadFifaDto>>() {
                });
    }

    public LocalidadFifaDto decrementar(String partidoCodigo, String localidadCodigo, int cantidad) {
        return client.target(baseUrl)
                .path("/api/partidos/{codigo}/localidades/{localidad}/decrementar")
                .resolveTemplate("codigo", partidoCodigo)
                .resolveTemplate("localidad", localidadCodigo)
                .queryParam("cantidad", cantidad)
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json("{}"), LocalidadFifaDto.class);
    }

    /**
     * Integracion REST: busca la localidad del partido por su descripcion y
     * decrementa su disponibilidad en FedFutbol.
     */
    public boolean decrementarPorDescripcion(String partidoCodigo, String descripcion, int cantidad) {
        try {
            return listarLocalidades(partidoCodigo).stream()
                    .filter(l -> descripcion != null && descripcion.equalsIgnoreCase(l.descripcion()))
                    .findFirst()
                    .map(l -> {
                        decrementar(partidoCodigo, l.codigo(), cantidad);
                        return true;
                    })
                    .orElse(false);
        } catch (RuntimeException ex) {
            LOG.log(Level.WARNING, "No se pudo decrementar la disponibilidad en FedFutbol para "
                    + partidoCodigo + " / " + descripcion, ex);
            return false;
        }
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    private String resolveBaseUrl() {
        String property = System.getProperty("fifa.ws.url");
        if (property != null && !property.isBlank()) {
            return property;
        }
        String env = System.getenv("FIFA_WS_URL");
        return (env == null || env.isBlank()) ? "http://localhost:8082" : env;
    }

    @PreDestroy
    void close() {
        client.close();
    }
}
