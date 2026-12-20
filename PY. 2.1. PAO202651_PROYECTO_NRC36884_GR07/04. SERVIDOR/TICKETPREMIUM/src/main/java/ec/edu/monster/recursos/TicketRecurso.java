package ec.edu.monster.recursos;
import ec.edu.monster.servicios.*;import ec.edu.monster.modelos.DTO.Contratos.*;import ec.edu.monster.modelos.DAO.BaseDAO;import ec.edu.monster.controladores.ControlAcceso;import ec.edu.monster.conexion.ConexionBDD;import jakarta.ws.rs.*;import jakarta.ws.rs.core.*;import java.util.*;import java.sql.*;
@Path("/") @Produces(MediaType.APPLICATION_JSON) @Consumes(MediaType.APPLICATION_JSON) public class TicketRecurso {
 private final TicketServicio service=new TicketServicio();
 @GET @Path("health")public Response health(){try(var c=ConexionBDD.abrir()){BaseDAO.uno(c,"SELECT 1 ok");return Json.respuesta(Map.of("status","ok","database","MySQL","service","TicketPremium Java RESTful"));}catch(SQLException e){throw new IllegalStateException(e);}}
 @POST @Path("reservas")public Response reservar(String body,@Context HttpHeaders h){service.reservar(ControlAcceso.cliente(h),Json.leer(body,Reserva.class));return Json.respuesta(Map.of("mensaje","Reserva confirmada por 10 minutos."));}
 @DELETE @Path("reservas")public Response liberar(@Context HttpHeaders h){service.liberar(ControlAcceso.cliente(h));return Json.respuesta(Map.of("ok",true));}
 @POST @Path("compras")public Response comprar(String body,@Context HttpHeaders h){return Json.respuesta(service.comprarPorFederacion(ControlAcceso.cliente(h),Json.leer(body,Compra.class)));}
 @GET @Path("facturas")public Response facturas(@Context HttpHeaders h){return Json.respuesta(service.facturas(ControlAcceso.cliente(h)));}
 @GET @Path("facturas/{numero}")public Response factura(@PathParam("numero")String n,@Context HttpHeaders h){return Json.respuesta(service.factura(ControlAcceso.cliente(h),n));}
 @GET @Path("credito/evaluar")public Response credito(@Context HttpHeaders h){String cedula=ControlAcceso.cliente(h);try(var c=ConexionBDD.abrir()){return Json.respuesta(new CreditoServicio().evaluar(c,cedula));}catch(SQLException e){throw new IllegalStateException(e);}}
 @GET @Path("reportes/ventas/{codigo}")public Response ventas(@PathParam("codigo")String codigo,@Context HttpHeaders h){ControlAcceso.admin(h);return Json.respuesta(new AdministracionServicio().ventas(codigo));}
}

