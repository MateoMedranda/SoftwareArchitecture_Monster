package ec.edu.monster.configuracion;
import ec.edu.monster.BuildConfig;
public final class ConfiguracionSoap {
 private static String url=normalizar(BuildConfig.EUREKABANK_SOAP_URL);
 public static String baseUrl(){return url;}public static String urlBase(){return url;}
 public static void establecerUrl(String value){url=normalizar(value);}
 private static String normalizar(String value){try{java.net.URI u=new java.net.URI(value.trim());if(!("http".equals(u.getScheme())||"https".equals(u.getScheme()))||u.getHost()==null||u.getUserInfo()!=null||u.getQuery()!=null||u.getFragment()!=null||!(u.getPath().isEmpty()||"/".equals(u.getPath())))throw new IllegalArgumentException();return value.trim().replaceAll("/+$","");}catch(Exception e){throw new IllegalArgumentException("Usa http(s)://servidor:puerto, sin /api ni contexto REST.");}}
}
