package ec.edu.monster.ticketprem.web;

import ec.edu.monster.ticketprem.service.FacturacionService;
import ec.edu.monster.ticketprem.web.dto.ReportePartidoResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/reportes")
@Produces(MediaType.APPLICATION_JSON)
public class ReporteResource {

    @Inject
    FacturacionService facturacionService;

    @GET
    @Path("/ventas/partido/{codigo}")
    public ReportePartidoResponse resumenVentasPartido(@PathParam("codigo") String codigo) {
        return facturacionService.reportePartido(codigo);
    }
}
