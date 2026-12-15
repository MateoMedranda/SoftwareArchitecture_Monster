package ec.edu.monster.ticketprem.web;

import ec.edu.monster.ticketprem.service.FacturacionService;
import ec.edu.monster.ticketprem.web.dto.FacturaRequest;
import ec.edu.monster.ticketprem.web.dto.FacturaResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Context;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/facturas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FacturaResource {

    @Context HttpServletRequest request;

    @Inject
    FacturacionService facturacionService;

    @GET
    public Response listar(@QueryParam("cliente") String clienteCedula) {
        String sessionUser = AuthResource.user(request);
        if (sessionUser == null) return Response.status(401).entity("Inicia sesión para ver tus compras.").build();
        if (AuthResource.isAdmin(request)) {
            return Response.ok(facturacionService.listarFacturas()).build();
        }
        if (clienteCedula != null && !clienteCedula.isBlank() && !sessionUser.equals(clienteCedula)) {
            return Response.status(403).entity("Solo puedes consultar tus propias compras.").build();
        }
        return Response.ok(facturacionService.listarFacturasPorCliente(sessionUser)).build();
    }

    @GET
    @Path("/{numero}")
    public FacturaResponse obtener(@PathParam("numero") String numero) {
        requireSession();
        FacturaResponse factura = facturacionService.obtenerFactura(numero);
        if (!AuthResource.isAdmin(request) && !AuthResource.user(request).equals(factura.clienteCedula())) {
            throw new jakarta.ws.rs.ForbiddenException("Solo puedes consultar tus propias compras.");
        }
        return factura;
    }

    @POST
    public FacturaResponse crear(FacturaRequest request) {
        String user = requireSession();
        if (!AuthResource.isAdmin(this.request) && !user.equals(request.clienteCedula())) {
            throw new jakarta.ws.rs.ForbiddenException("La compra debe pertenecer a la sesión iniciada.");
        }
        return facturacionService.crearFactura(request);
    }

    private String requireSession() {
        String user = AuthResource.user(request);
        if (user == null) throw new jakarta.ws.rs.NotAuthorizedException("Inicia sesión.");
        return user;
    }
}
