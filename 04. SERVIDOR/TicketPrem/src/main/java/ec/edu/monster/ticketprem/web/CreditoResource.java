package ec.edu.monster.ticketprem.web;

import ec.edu.monster.ticketprem.service.CreditoService;
import ec.edu.monster.ticketprem.web.dto.CreditoResponse;
import ec.edu.monster.ticketprem.web.dto.EvaluacionCreditoResponse;
import ec.edu.monster.ticketprem.web.dto.SimulacionCreditoRequest;
import ec.edu.monster.ticketprem.web.dto.SimulacionCreditoResponse;
import ec.edu.monster.ticketprem.web.dto.SolicitudCreditoRequest;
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

import java.util.List;

@Path("/credito")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CreditoResource {

    @Context HttpServletRequest httpRequest;

    @Inject
    CreditoService creditoService;

    @GET
    @Path("/evaluar")
    public EvaluacionCreditoResponse evaluar(@QueryParam("cedula") String cedula) {
        requireOwnerOrAdmin(cedula);
        if (cedula == null || cedula.isBlank()) {
            throw new IllegalArgumentException("La cedula es obligatoria.");
        }
        return creditoService.evaluar(cedula);
    }

    @POST
    @Path("/simular")
    public SimulacionCreditoResponse simular(SimulacionCreditoRequest request) {
        return creditoService.simular(request);
    }

    @POST
    @Path("/solicitar")
    public CreditoResponse solicitar(SolicitudCreditoRequest request) {
        requireOwnerOrAdmin(request == null ? null : request.cedula());
        return creditoService.solicitar(request);
    }

    @GET
    @Path("/clientes/{cedula}")
    public List<CreditoResponse> listarPorCliente(@PathParam("cedula") String cedula) {
        requireOwnerOrAdmin(cedula);
        return creditoService.listarPorCedula(cedula);
    }

    private void requireOwnerOrAdmin(String cedula) {
        String user = AuthResource.user(httpRequest);
        if (user == null) throw new jakarta.ws.rs.NotAuthorizedException("Inicia sesión.");
        if (!AuthResource.isAdmin(httpRequest) && !user.equals(cedula)) {
            throw new jakarta.ws.rs.ForbiddenException("Solo puedes consultar tus propios créditos.");
        }
    }
}
