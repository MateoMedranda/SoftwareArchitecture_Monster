package ec.edu.monster.ticketprem.web;

import ec.edu.monster.ticketprem.service.FrankfurterService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.math.BigDecimal;

@Path("/monedas")
@Produces(MediaType.APPLICATION_JSON)
public class MonedaResource {
    @Inject FrankfurterService frankfurter;

    @GET
    @Path("/convertir")
    public FrankfurterService.Conversion convertir(@QueryParam("monto") BigDecimal amount,
                                                    @QueryParam("base") String base,
                                                    @QueryParam("destino") String quote) {
        return frankfurter.convertir(amount, base, quote);
    }
}
