package ec.edu.monster.ticketprem.web;

import ec.edu.monster.ticketprem.model.Estadio;
import ec.edu.monster.ticketprem.service.CatalogoService;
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

import java.util.List;

@Path("/estadios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EstadioResource {

    @Inject
    CatalogoService catalogoService;

    @GET
    public List<Estadio> listar(@QueryParam("pais") String paisCodigo) {
        return (paisCodigo == null || paisCodigo.isBlank())
                ? catalogoService.listarEstadios()
                : catalogoService.listarEstadiosPorPais(paisCodigo);
    }

    @GET
    @Path("/{codigo}")
    public Estadio obtener(@PathParam("codigo") String codigo) {
        return catalogoService.obtenerEstadio(codigo);
    }

    @POST
    public Estadio crear(Estadio estadio) {
        return catalogoService.crearEstadio(estadio);
    }

    @PUT
    @Path("/{codigo}")
    public Estadio actualizar(@PathParam("codigo") String codigo, Estadio estadio) {
        return catalogoService.actualizarEstadio(codigo, estadio);
    }

    @DELETE
    @Path("/{codigo}")
    public Response eliminar(@PathParam("codigo") String codigo) {
        catalogoService.eliminarEstadio(codigo);
        return Response.noContent().build();
    }
}
