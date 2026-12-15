package ec.edu.monster.ticketprem.web;

import ec.edu.monster.ticketprem.service.CatalogoService;
import ec.edu.monster.ticketprem.web.dto.ClienteRequest;
import ec.edu.monster.ticketprem.web.dto.ClienteResponse;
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
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Context;

import java.util.List;

@Path("/clientes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClienteResource {

    @Context HttpServletRequest request;

    @Inject
    CatalogoService catalogoService;

    @GET
    public List<ClienteResponse> listar() {
        requireAdmin();
        return catalogoService.listarClientes();
    }

    @GET
    @Path("/{cedula}")
    public ClienteResponse obtener(@PathParam("cedula") String cedula) {
        requireOwnerOrAdmin(cedula);
        return catalogoService.obtenerCliente(cedula);
    }

    @POST
    public ClienteResponse crear(ClienteRequest request) {
        if (!AuthResource.isAdmin(this.request)) {
            throw new jakarta.ws.rs.ForbiddenException("El registro público usa /auth/registro.");
        }
        return catalogoService.crearCliente(request);
    }

    @PUT
    @Path("/{cedula}")
    public ClienteResponse actualizar(@PathParam("cedula") String cedula, ClienteRequest request) {
        requireAdmin();
        return catalogoService.actualizarCliente(cedula, request);
    }

    @DELETE
    @Path("/{cedula}")
    public Response eliminar(@PathParam("cedula") String cedula) {
        requireAdmin();
        catalogoService.eliminarCliente(cedula);
        return Response.noContent().build();
    }

    private void requireAdmin() {
        if (!AuthResource.isAdmin(request)) throw new jakarta.ws.rs.ForbiddenException("Solo administración.");
    }

    private void requireOwnerOrAdmin(String cedula) {
        String user = AuthResource.user(request);
        if (user == null) throw new jakarta.ws.rs.NotAuthorizedException("Inicia sesión.");
        if (!AuthResource.isAdmin(request) && !user.equals(cedula)) {
            throw new jakarta.ws.rs.ForbiddenException("Solo puedes consultar tu propio perfil.");
        }
    }
}
