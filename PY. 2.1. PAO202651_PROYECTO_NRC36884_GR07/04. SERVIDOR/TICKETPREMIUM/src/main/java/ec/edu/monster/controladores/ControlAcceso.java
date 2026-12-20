package ec.edu.monster.controladores;
import ec.edu.monster.servicios.SeguridadServicio;import ec.edu.monster.configuracion.Configuracion;import ec.edu.monster.recursos.Json.Problema;import jakarta.ws.rs.core.HttpHeaders;import java.util.*;
public final class ControlAcceso {
 public static String cliente(HttpHeaders h){return new SeguridadServicio().usuario(h.getHeaderString("Authorization"),false).get("Cedula").toString();}
 public static String admin(HttpHeaders h){return new SeguridadServicio().usuario(h.getHeaderString("Authorization"),true).get("Cedula").toString();}
 public static void interno(HttpHeaders h){if(!Objects.equals(h.getHeaderString("X-Service-Key"),Configuracion.get("SERVICE_KEY","ticketpremium-java-servicios-2027")))throw new Problema(403,"Servicio no autorizado.");}
 private ControlAcceso(){}
}

