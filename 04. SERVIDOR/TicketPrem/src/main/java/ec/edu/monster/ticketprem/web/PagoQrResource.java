package ec.edu.monster.ticketprem.web;

import ec.edu.monster.ticketprem.service.PagoQrService;
import ec.edu.monster.ticketprem.web.dto.ConfirmarPagoQrRequest;
import ec.edu.monster.ticketprem.web.dto.CrearPagoQrRequest;
import ec.edu.monster.ticketprem.web.dto.CrearPagoQrCheckoutRequest;
import ec.edu.monster.ticketprem.web.dto.EstadoPagoQrResponse;
import ec.edu.monster.ticketprem.web.dto.PagoQrResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Context;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;

@Path("/pagos")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class PagoQrResource {
    @Inject PagoQrService pagoQrService;
    @Context HttpServletRequest request;

    @POST
    @Path("/qr")
    public PagoQrResponse crear(CrearPagoQrRequest request) {
        return pagoQrService.crear(request);
    }

    @POST
    @Path("/qr/checkout")
    public PagoQrResponse checkout(CrearPagoQrCheckoutRequest request) {
        return pagoQrService.checkout(request);
    }

    @GET
    @Path("/{id}")
    public EstadoPagoQrResponse estado(@PathParam("id") String id) {
        return pagoQrService.estado(id);
    }

    @POST
    @Path("/{id}/confirmacion")
    public EstadoPagoQrResponse confirmar(@PathParam("id") String id,
                                           ConfirmarPagoQrRequest request,
                                           @HeaderParam("X-TicketPrem-Signature") String signature) {
        return pagoQrService.confirmar(id, request, signature);
    }

    @GET
    public Response listar() {
        if (!AuthResource.isAdmin(request)) throw new jakarta.ws.rs.ForbiddenException("Solo administración.");
        return Response.ok(pagoQrService.listar()).build();
    }
}
