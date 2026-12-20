package ec.edu.monster.recursos;
import ec.edu.monster.servicios.SeguridadServicio;import ec.edu.monster.modelos.DTO.Contratos.*;import jakarta.ws.rs.*;import jakarta.ws.rs.core.*;import java.util.Map;
@Path("auth") @Produces(MediaType.APPLICATION_JSON) @Consumes(MediaType.APPLICATION_JSON) public class AutenticacionRecurso {
 private final SeguridadServicio service=new SeguridadServicio();
 @POST @Path("login")public Response login(String body){return Json.respuesta(service.login(Json.leer(body,Login.class)));}
 @POST @Path("registro")public Response registrar(String body){return Json.respuesta(service.registrar(Json.leer(body,Registro.class)));}
 @POST @Path("logout")public Response salir(@Context HttpHeaders h){service.salir(h.getHeaderString("Authorization"));return Json.respuesta(Map.of("ok",true));}
}

