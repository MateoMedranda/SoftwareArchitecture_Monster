package ec.edu.monster.ticketprem.web;

import ec.edu.monster.ticketprem.service.OsrmService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/mapa/estadios")
@Produces(MediaType.APPLICATION_JSON)
public class MapaResource {
    @Inject OsrmService osrm;

    @GET
    @Path("/{codigo}/ruta")
    public OsrmService.Route ruta(@PathParam("codigo") String codigo,
                                  @QueryParam("origenLat") Double originLat,
                                  @QueryParam("origenLon") Double originLon) {
        if (originLat == null || originLon == null) {
            throw new IllegalArgumentException("origenLat y origenLon son obligatorios.");
        }
        return osrm.ruta(codigo, originLat, originLon);
    }
}
