package ec.edu.monster.recursos;
import ec.edu.monster.servicios.*;import ec.edu.monster.controladores.ControlAcceso;import jakarta.ws.rs.*;import jakarta.ws.rs.core.*;
@Path("partidos") @Produces(MediaType.APPLICATION_JSON) public class PartidosRecurso {
 private final TicketServicio service=new TicketServicio();
 @GET public Response listar(@QueryParam("q")@DefaultValue("")String q){return Json.respuesta(service.partidos(q));}
 @GET @Path("{codigo}/localidades")public Response localidades(@PathParam("codigo")String codigo){return Json.respuesta(service.localidades(codigo));}
 @GET @Path("{codigo}/asientos")public Response asientos(@PathParam("codigo")String codigo){return Json.respuesta(service.asientos(codigo));}
 @GET @Path("{codigo}/ocupacion")public Response ocupacion(@PathParam("codigo")String codigo,@Context HttpHeaders h){ControlAcceso.admin(h);return Json.respuesta(new AdministracionServicio().ocupacion(codigo));}
}

