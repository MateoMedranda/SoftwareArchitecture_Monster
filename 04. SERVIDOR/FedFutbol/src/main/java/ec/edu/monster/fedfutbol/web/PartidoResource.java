package ec.edu.monster.fedfutbol.web;

import ec.edu.monster.fedfutbol.service.PartidoService;
import ec.edu.monster.fedfutbol.web.dto.AsientoResponse;
import ec.edu.monster.fedfutbol.web.dto.LocalidadResponse;
import ec.edu.monster.fedfutbol.web.dto.PartidoResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/partidos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PartidoResource {

    @Inject
    PartidoService partidoService;

    /**
     * WS RESTFUL 1: partidos con fecha mayor o igual a la fecha actual.
     */
    @GET
    public List<PartidoResponse> listarDisponibles() {
        return partidoService.listarPartidosDisponibles();
    }

    @GET
    @Path("/todos")
    public List<PartidoResponse> listarTodos() {
        return partidoService.listarTodos();
    }

    @GET
    @Path("/{codigo}")
    public PartidoResponse obtener(@PathParam("codigo") String codigo) {
        return partidoService.obtenerPartido(codigo);
    }

    /**
     * WS RESTFUL 2: localidades con disponibilidad mayor a cero y su precio.
     */
    @GET
    @Path("/{codigo}/localidades")
    public List<LocalidadResponse> listarLocalidades(@PathParam("codigo") String codigo) {
        return partidoService.listarLocalidadesDisponibles(codigo);
    }

    @GET
    @Path("/{codigo}/localidades/todas")
    public List<LocalidadResponse> listarTodasLasLocalidades(@PathParam("codigo") String codigo) {
        return partidoService.listarTodasLasLocalidades(codigo);
    }

    /**
     * WS RESTFUL 3: decrementa de forma atomica la disponibilidad al comprar boletos.
     */
    @POST
    @Path("/{codigo}/localidades/{localidadCodigo}/decrementar")
    public LocalidadResponse decrementar(@PathParam("codigo") String codigo,
                                         @PathParam("localidadCodigo") String localidadCodigo,
                                         @QueryParam("cantidad") Integer cantidad) {
        return partidoService.decrementarDisponibilidad(
                codigo, localidadCodigo, cantidad == null ? 1 : cantidad);
    }

    @GET
    @Path("/{codigo}/localidades/{localidadCodigo}/asientos")
    public List<AsientoResponse> listarAsientos(@PathParam("codigo") String codigo,
                                                @PathParam("localidadCodigo") String localidadCodigo) {
        return partidoService.listarAsientos(codigo, localidadCodigo);
    }

    @GET
    @Path("/ping")
    public String ping() {
        return "FedFutbol RESTful operativo";
    }
}
