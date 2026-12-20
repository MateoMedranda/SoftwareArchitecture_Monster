package ec.edu.monster.recursos;
import com.fasterxml.jackson.databind.*;import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;import jakarta.ws.rs.core.Response;import java.util.*;
public final class Json {
 public static final ObjectMapper MAPPER=new ObjectMapper().registerModule(new JavaTimeModule()).configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES,true).configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,false).configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS,false);
 public static String escribir(Object o){try{return MAPPER.writeValueAsString(o);}catch(Exception e){throw new IllegalStateException("No se pudo preparar la respuesta",e);}}
 public static <T>T leer(String raw,Class<T>type){try{return MAPPER.readValue(raw,type);}catch(Exception e){throw new Problema(400,"JSON inválido. Compruebe los campos enviados.");}}
 @SuppressWarnings("unchecked")public static Map<String,Object> mapa(String raw){return leer(raw,LinkedHashMap.class);}
 public static Response respuesta(Object o){return Response.ok(escribir(o),"application/json;charset=UTF-8").build();}
 public static class Problema extends RuntimeException{public final int status;public Problema(int s,String m){super(m);status=s;}}
 private Json(){}
}

