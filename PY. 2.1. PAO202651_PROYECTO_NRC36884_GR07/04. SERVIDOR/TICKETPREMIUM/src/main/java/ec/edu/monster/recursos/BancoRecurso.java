package ec.edu.monster.recursos;
import ec.edu.monster.servicios.CreditoServicio;import ec.edu.monster.controladores.ControlAcceso;import ec.edu.monster.conexion.ConexionBDD;import jakarta.ws.rs.*;import jakarta.ws.rs.core.*;import java.sql.*;
@Path("banco") @Produces(MediaType.APPLICATION_JSON) public class BancoRecurso {
 @GET @Path("credito/evaluar/{cedula}")public Response evaluar(@PathParam("cedula")String cedula,@Context HttpHeaders h){ControlAcceso.interno(h);try(var c=ConexionBDD.abrir()){return Json.respuesta(new CreditoServicio().evaluar(c,cedula));}catch(SQLException e){throw new IllegalStateException(e);}}
}

