package ec.edu.monster.ticketprem.web;

import ec.edu.monster.ticketprem.model.Localidad;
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

@Path("/localidades")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LocalidadResource {

    @Inject
    CatalogoService catalogoService;

    @GET
    public List<Localidad> listar(@QueryParam("estadio") String estadioCodigo) {
        return (estadioCodigo == null || estadioCodigo.isBlank())
                ? catalogoService.listarLocalidades()
                : catalogoService.listarLocalidadesPorEstadio(estadioCodigo);
    }

    @GET
    @Path("/{codigo}")
    public Localidad obtener(@PathParam("codigo") String codigo) {
        return catalogoService.obtenerLocalidad(codigo);
    }

    @POST
    public Localidad crear(Localidad localidad) {
        return catalogoService.crearLocalidad(localidad);
    }

    @PUT
    @Path("/{codigo}")
    public Localidad actualizar(@PathParam("codigo") String codigo, Localidad localidad) {
        return catalogoService.actualizarLocalidad(codigo, localidad);
    }

    @DELETE
    @Path("/{codigo}")
    public Response eliminar(@PathParam("codigo") String codigo) {
        catalogoService.eliminarLocalidad(codigo);
        return Response.noContent().build();
    }
}
