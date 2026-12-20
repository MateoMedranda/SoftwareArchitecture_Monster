package ec.edu.monster.modelos;
import java.io.Serializable;import java.util.*;import java.math.*;import java.time.*;import java.time.format.DateTimeFormatter;
public final class Modelos {
 public static Object valor(Map<String,Object> row,String key){if(row==null)return null;for(var e:row.entrySet())if(e.getKey().equalsIgnoreCase(key))return e.getValue();return null;}
 public static String s(Map<String,Object> row,String key){return Objects.toString(valor(row,key),"");}
 public static BigDecimal n(Map<String,Object> row,String key){Object v=valor(row,key);return v==null||v.toString().isBlank()?BigDecimal.ZERO:new BigDecimal(v.toString());}
 public static int i(Map<String,Object> row,String key){return n(row,key).intValue();}
 public static boolean b(Map<String,Object> row,String key){return Boolean.parseBoolean(s(row,key));}
 @SuppressWarnings("unchecked") public static Map<String,Object> mapa(Object o){return o instanceof Map?(Map<String,Object>)o:new LinkedHashMap<>();}
 @SuppressWarnings("unchecked") public static List<Map<String,Object>> lista(Object o){return o instanceof List?(List<Map<String,Object>>)o:new ArrayList<>();}
 public static String dinero(Object value){return "USD "+new BigDecimal(Objects.toString(value,"0")).setScale(2,RoundingMode.HALF_UP).toPlainString();}
 public static String fecha(String value){try{var local=value.endsWith("Z")?Instant.parse(value).atZone(ZoneId.systemDefault()):LocalDateTime.parse(value).atZone(ZoneOffset.UTC).withZoneSameInstant(ZoneId.systemDefault());return local.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));}catch(Exception e){return value;}}
 public static class ApiException extends RuntimeException{public final int status;public ApiException(int status,String message){super(message);this.status=status;}}
 private Modelos(){}
}

