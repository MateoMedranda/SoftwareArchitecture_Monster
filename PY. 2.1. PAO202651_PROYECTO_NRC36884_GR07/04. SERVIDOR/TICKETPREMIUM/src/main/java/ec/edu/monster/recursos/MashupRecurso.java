package ec.edu.monster.recursos;
import ec.edu.monster.servicios.MashupServicio;import jakarta.ws.rs.*;import jakarta.ws.rs.core.*;import java.math.BigDecimal;
@Path("mashups")@Produces(MediaType.APPLICATION_JSON)public class MashupRecurso {
 private final MashupServicio service=new MashupServicio();
 @GET @Path("estadios")public Response estadios(@QueryParam("q")@DefaultValue("")String q){return Json.respuesta(service.estadios(q));}
 @GET @Path("monedas")public Response monedas(@QueryParam("importe")BigDecimal importe,@QueryParam("origen")@DefaultValue("USD")String origen,@QueryParam("destino")@DefaultValue("EUR")String destino){return Json.respuesta(service.convertir(importe,origen,destino));}
 @GET @Path("rutas")public Response rutas(@QueryParam("estadio")String estadio,@QueryParam("lat")double lat,@QueryParam("lon")double lon){return Json.respuesta(service.ruta(estadio,lat,lon));}
}

