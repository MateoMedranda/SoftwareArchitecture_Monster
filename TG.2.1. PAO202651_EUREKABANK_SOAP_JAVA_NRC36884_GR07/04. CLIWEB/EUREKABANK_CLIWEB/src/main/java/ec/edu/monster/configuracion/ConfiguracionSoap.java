package ec.edu.monster.configuracion;
import java.util.Properties;
import java.nio.file.*;
public final class ConfiguracionSoap {
 private ConfiguracionSoap(){}
 public static String baseUrl(){
  String value=System.getProperty("EUREKABANK_SOAP_URL",System.getenv("EUREKABANK_SOAP_URL"));
  if(value==null||value.isBlank()){
   String file=System.getProperty("EUREKABANK_CLIENT_ENV_FILE",System.getProperty("ENV_FILE",System.getenv("ENV_FILE")));
   if(file!=null)try(var in=Files.newInputStream(Path.of(file))){Properties p=new Properties();p.load(in);value=p.getProperty("EUREKABANK_SOAP_URL");}catch(Exception ignored){}
  }
  if(value==null||value.isBlank())value="http://127.0.0.1:8080";
  return value.replaceAll("/+$","");
 }
}
