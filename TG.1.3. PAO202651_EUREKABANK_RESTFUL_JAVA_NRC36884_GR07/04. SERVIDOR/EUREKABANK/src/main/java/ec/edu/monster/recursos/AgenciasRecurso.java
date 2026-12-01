package ec.edu.monster.recursos;

import ec.edu.monster.servicios.AgenciaServicio;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.Map;

/** Catalogo publico de agencias; las operaciones bancarias conservan su autenticacion. */
@Stateless
@Path("agencias")
@Produces(MediaType.APPLICATION_JSON)
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class AgenciasRecurso {
    private static final Logger LOG = Logger.getLogger(AgenciasRecurso.class.getName());
    @EJB
    private AgenciaServicio servicio;

    @GET
    public Response listar() {
        try {
            return Response.ok(servicio.listarActivas()).build();
        } catch (RuntimeException error) {
            LOG.log(Level.SEVERE, "No se pudo consultar el catalogo de agencias.", error);
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(Map.of("codigo", "AGENCIAS_NO_DISPONIBLES",
                            "mensaje", "El catalogo de agencias no esta disponible. Intente nuevamente."))
                    .build();
        }
    }
}
