package ec.edu.monster.servicios;
import com.google.gson.*;import ec.edu.monster.modelos.Modelos;import ec.edu.monster.modelos.Modelos.ApiException;import java.net.*;import java.net.http.*;import java.time.Duration;import java.util.*;
public class ClienteRestTicket {
 public static final Gson JSON=new GsonBuilder().setObjectToNumberStrategy(ToNumberPolicy.BIG_DECIMAL).create();
 private final String base;private String token="";private final HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
 public ClienteRestTicket(String url){if(url==null||!url.matches("https?://.+"))throw new IllegalArgumentException("URL REST inválida");base=url.replaceAll("/+$","");}
 public void token(String value){token=value==null?"":value;}
 public Object pedir(String path,String method,Object body){try{var b=HttpRequest.newBuilder(URI.create(base+"/"+path)).timeout(Duration.ofSeconds(40)).header("Accept","application/json");if(!token.isBlank())b.header("Authorization","Bearer "+token);if(body!=null)b.header("Content-Type","application/json");b.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(JSON.toJson(body)));var response=client.send(b.build(),HttpResponse.BodyHandlers.ofString());Object data=response.body().isBlank()?new LinkedHashMap<>():JSON.fromJson(response.body(),Object.class);if(response.statusCode()<200||response.statusCode()>=300)throw new ApiException(response.statusCode(),Objects.toString(Modelos.valor(Modelos.mapa(data),"error"),"No se pudo completar la solicitud."));return data;}catch(ApiException e){throw e;}catch(Exception e){throw new ApiException(503,"No se pudo conectar con el servidor. Comprueba la URL y que Payara esté iniciado.");}}
 public Object get(String path){return pedir(path,"GET",null);}public Object post(String path,Object data){return pedir(path,"POST",data);}public Object put(String path,Object data){return pedir(path,"PUT",data);}public Object delete(String path){return pedir(path,"DELETE",null);}
 public static String encode(String text){return java.net.URLEncoder.encode(text,java.nio.charset.StandardCharsets.UTF_8);}
}

