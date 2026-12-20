package ec.edu.monster.recursos;
import ec.edu.monster.servicios.TicketServicio;import ec.edu.monster.modelos.DTO.Contratos.Venta;import ec.edu.monster.controladores.ControlAcceso;import jakarta.ws.rs.*;import jakarta.ws.rs.core.*;
@Path("fifa") @Produces(MediaType.APPLICATION_JSON) public class FifaRecurso {
 @POST @Path("confirmar-venta")@Consumes(MediaType.APPLICATION_JSON)public Response vender(String body,@Context HttpHeaders h){ControlAcceso.interno(h);var req=Json.leer(body,Venta.class);return Json.respuesta(new TicketServicio().comprar(req.Cedula(),req.Compra()));}
 @GET @Path("partidos")public Response partidos(@QueryParam("q")@DefaultValue("")String q){return Json.respuesta(new TicketServicio().partidos(q));}
}

