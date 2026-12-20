package ec.edu.monster.configuracion;
import java.nio.file.*;import java.util.*;import java.io.*;
public final class ConfiguracionRest {
 public static String url(){String override=System.getProperty("TICKETPREMIUM_API_URL",System.getenv("TICKETPREMIUM_API_URL"));if(override!=null&&!override.isBlank())return override;Properties p=new Properties();String explicit=System.getProperty("TICKETPREMIUM_CLIENT_ENV_FILE",System.getenv("TICKETPREMIUM_CLIENT_ENV_FILE"));List<Path> paths=new ArrayList<>();if(explicit!=null)paths.add(Path.of(explicit));paths.add(Path.of(".env"));try{Path jar=Path.of(ConfiguracionRest.class.getProtectionDomain().getCodeSource().getLocation().toURI());for(Path d=Files.isDirectory(jar)?jar:jar.getParent();d!=null;d=d.getParent())if(Files.exists(d.resolve("pom.xml"))){paths.add(d.resolve(".env"));break;}}catch(Exception ignored){}for(Path f:paths)if(Files.isRegularFile(f)){try(var r=Files.newBufferedReader(f)){p.load(r);}catch(IOException e){throw new IllegalStateException("No se pudo leer .env",e);}break;}return p.getProperty("TICKETPREMIUM_API_URL","http://localhost:9083/TICKETPREMIUM_RESTFUL/api");}
 private ConfiguracionRest(){}
}

