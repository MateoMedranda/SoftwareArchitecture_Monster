package ec.edu.monster.ticketprem.web;

import ec.edu.monster.ticketprem.model.Pais;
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
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/paises")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PaisResource {

    @Inject
    CatalogoService catalogoService;

    @GET
    public List<Pais> listar() {
        return catalogoService.listarPaises();
    }

    @GET
    @Path("/{codigo}")
    public Pais obtener(@PathParam("codigo") String codigo) {
        return catalogoService.obtenerPais(codigo);
    }

    @POST
    public Pais crear(Pais pais) {
        return catalogoService.crearPais(pais);
    }

    @PUT
    @Path("/{codigo}")
    public Pais actualizar(@PathParam("codigo") String codigo, Pais pais) {
        return catalogoService.actualizarPais(codigo, pais);
    }

    @DELETE
    @Path("/{codigo}")
    public Response eliminar(@PathParam("codigo") String codigo) {
        catalogoService.eliminarPais(codigo);
        return Response.noContent().build();
    }
}
