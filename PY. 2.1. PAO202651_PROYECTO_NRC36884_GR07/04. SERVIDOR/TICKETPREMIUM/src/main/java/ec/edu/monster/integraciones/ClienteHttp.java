package ec.edu.monster.integraciones;
import ec.edu.monster.recursos.Json;import ec.edu.monster.recursos.Json.Problema;import java.net.*;import java.net.http.*;import java.time.Duration;import java.util.*;
public final class ClienteHttp {
 private static final HttpClient CLIENT=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
 public static Map<String,Object> solicitar(String url,String metodo,Object body,String key){try{var b=HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(25)).header("Accept","application/json").header("User-Agent","TicketPremium-Java/1.0");if(key!=null)b.header("X-Service-Key",key);if(body!=null)b.header("Content-Type","application/json");b.method(metodo,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(Json.escribir(body)));var res=CLIENT.send(b.build(),HttpResponse.BodyHandlers.ofString());var data=Json.mapa(res.body());if(Set.of("NoRoute","NoSegment").contains(Objects.toString(data.get("code"),"")))throw new Problema(422,"No existe conexión vial para automóvil entre los puntos.");if(res.statusCode()<200||res.statusCode()>=300)throw new Problema(res.statusCode(),Objects.toString(data.get("error"),"Proveedor no disponible."));return data;}catch(Problema p){throw p;}catch(Exception e){throw new Problema(503,"No se pudo contactar al proveedor. Intente nuevamente.");}}
 private ClienteHttp(){}
}

