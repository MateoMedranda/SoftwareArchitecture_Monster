package ec.edu.monster.ticketprem.web;

import ec.edu.monster.ticketprem.service.FifaClient;
import ec.edu.monster.ticketprem.web.dto.LocalidadFifaDto;
import ec.edu.monster.ticketprem.web.dto.PartidoFifaDto;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import java.util.Map;

@Path("/fifa")
@Produces(MediaType.APPLICATION_JSON)
public class FifaResource {

    @Inject
    FifaClient fifaClient;

    @GET
    @Path("/partidos")
    public List<PartidoFifaDto> listarPartidos() {
        return fifaClient.listarPartidos();
    }

    @GET
    @Path("/partidos/{codigo}/localidades")
    public List<LocalidadFifaDto> listarLocalidades(@PathParam("codigo") String codigo) {
        return fifaClient.listarLocalidades(codigo);
    }

    @GET
    @Path("/estado")
    public Map<String, String> estado() {
        return Map.of("servicio", "TicketPrem", "integracion", fifaClient.getBaseUrl());
    }
}
