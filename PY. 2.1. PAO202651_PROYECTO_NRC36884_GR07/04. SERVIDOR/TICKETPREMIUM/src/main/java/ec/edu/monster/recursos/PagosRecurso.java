package ec.edu.monster.recursos;
import ec.edu.monster.servicios.*;import ec.edu.monster.modelos.DTO.Contratos.*;import ec.edu.monster.modelos.DAO.BaseDAO;import ec.edu.monster.controladores.ControlAcceso;import ec.edu.monster.conexion.ConexionBDD;import jakarta.ws.rs.*;import jakarta.ws.rs.core.*;import java.sql.*;
@Path("pagos") @Produces(MediaType.APPLICATION_JSON) @Consumes(MediaType.APPLICATION_JSON) public class PagosRecurso {
 private final TicketServicio service=new TicketServicio();
 @POST @Path("qr")public Response qr(String body,@Context HttpHeaders h){return Json.respuesta(service.generarQr(ControlAcceso.cliente(h),Json.leer(body,Compra.class)));}
 @GET @Path("qr/{token}")public Response consultar(@PathParam("token")String token,@Context HttpHeaders h){return Json.respuesta(service.consultarQr(ControlAcceso.cliente(h),token));}
 @POST @Path("qr/resolver")public Response resolver(String body,@Context HttpHeaders h){return Json.respuesta(service.consultarQr(ControlAcceso.cliente(h),Json.leer(body,Contenido.class).Contenido()));}
 @POST @Path("qr/confirmar")public Response confirmar(String body,@Context HttpHeaders h){String cedula=ControlAcceso.cliente(h);return Json.respuesta(service.comprarPorFederacion(cedula,service.solicitudQr(cedula,Json.leer(body,Confirmacion.class))));}
 @GET @Path("cuentas")public Response cuentas(@Context HttpHeaders h){String cedula=ControlAcceso.cliente(h);try(var c=ConexionBDD.abrir()){return Json.respuesta(new PagoServicio().cuentas(c,cedula));}catch(SQLException e){throw new IllegalStateException(e);}}
 @GET @Path("comprobantes/{numero}")public Response comprobante(@PathParam("numero")String numero,@Context HttpHeaders h){String cedula=ControlAcceso.cliente(h);try(var c=ConexionBDD.abrir()){if(BaseDAO.uno(c,"SELECT Numero FROM Facturas WHERE Numero=? AND ClienteCedula=?",numero,cedula)==null)throw new Json.Problema(404,"Factura no encontrada.");var pago=new PagoServicio().comprobante(c,numero);if(pago==null)throw new Json.Problema(404,"La factura no tiene pago bancario QR.");return Json.respuesta(pago);}catch(SQLException e){throw new IllegalStateException(e);}}
}

