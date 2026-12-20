package ec.edu.monster.recursos;
import ec.edu.monster.servicios.AdministracionServicio;import ec.edu.monster.controladores.ControlAcceso;import jakarta.ws.rs.*;import jakarta.ws.rs.core.*;import java.util.Map;
@Path("admin") @Produces(MediaType.APPLICATION_JSON) public class AdministracionRecurso {
 private final AdministracionServicio service=new AdministracionServicio();private String tabla(String raw){return AdministracionServicio.CAMPOS.keySet().stream().filter(t->t.equalsIgnoreCase(raw)).findFirst().orElseThrow(()->new Json.Problema(400,"Catálogo no permitido."));}
 @GET @Path("{tabla}")public Response listar(@PathParam("tabla")String tabla,@Context HttpHeaders h){ControlAcceso.admin(h);return Json.respuesta(service.listar(tabla(tabla)));}
 @POST @Path("{tabla}")@Consumes(MediaType.APPLICATION_JSON)public Response crear(@PathParam("tabla")String tabla,String body,@Context HttpHeaders h){ControlAcceso.admin(h);return Json.respuesta(service.guardar(tabla(tabla),null,Json.mapa(body)));}
 @PUT @Path("{tabla}/{id}")@Consumes(MediaType.APPLICATION_JSON)public Response editar(@PathParam("tabla")String tabla,@PathParam("id")String id,String body,@Context HttpHeaders h){ControlAcceso.admin(h);return Json.respuesta(service.guardar(tabla(tabla),id,Json.mapa(body)));}
 @DELETE @Path("{tabla}/{id}")public Response borrar(@PathParam("tabla")String tabla,@PathParam("id")String id,@Context HttpHeaders h){service.eliminar(tabla(tabla),id,ControlAcceso.admin(h));return Json.respuesta(Map.of("mensaje","Registro eliminado."));}
}

