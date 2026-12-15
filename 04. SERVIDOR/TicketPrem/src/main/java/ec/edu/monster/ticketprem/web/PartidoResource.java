package ec.edu.monster.ticketprem.web;

import ec.edu.monster.ticketprem.model.Partido;
import ec.edu.monster.ticketprem.service.CatalogoService;
import ec.edu.monster.ticketprem.web.dto.AsientoResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Context;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

@Path("/partidos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PartidoResource {

    @Context HttpServletRequest request;

    @Inject
    CatalogoService catalogoService;

    @GET
    public List<Partido> listarDisponibles() {
        return catalogoService.listarPartidosDisponibles();
    }

    @GET
    @Path("/todos")
    public List<Partido> listarTodos() {
        requireAdmin();
        return catalogoService.listarPartidos();
    }

    @GET
    @Path("/{codigo}")
    public Partido obtener(@PathParam("codigo") String codigo) {
        return catalogoService.obtenerPartido(codigo);
    }

    @POST
    public Partido crear(Partido partido) {
        requireAdmin();
        return catalogoService.crearPartido(partido);
    }

    @PUT
    @Path("/{codigo}")
    public Partido actualizar(@PathParam("codigo") String codigo, Partido partido) {
        requireAdmin();
        return catalogoService.actualizarPartido(codigo, partido);
    }

    @DELETE
    @Path("/{codigo}")
    public Response eliminar(@PathParam("codigo") String codigo) {
        requireAdmin();
        catalogoService.eliminarPartido(codigo);
        return Response.noContent().build();
    }

    @GET
    @Path("/{codigo}/asientos")
    public List<AsientoResponse> listarAsientos(@PathParam("codigo") String codigo,
                                                @QueryParam("estado") String estado) {
        return catalogoService.listarAsientos(codigo, estado);
    }

    @GET
    @Path("/{codigo}/localidades/{localidadCodigo}/asientos")
    public List<AsientoResponse> listarAsientosPorLocalidad(
            @PathParam("codigo") String codigo,
            @PathParam("localidadCodigo") String localidadCodigo) {
        return catalogoService.listarAsientosPorLocalidad(codigo, localidadCodigo);
    }

    @GET
    @Path("/ping")
    public String ping() {
        return "TicketPrem RESTful operativo";
    }

    private void requireAdmin() {
        if (!AuthResource.isAdmin(request)) throw new jakarta.ws.rs.ForbiddenException("Solo administración.");
    }
}
