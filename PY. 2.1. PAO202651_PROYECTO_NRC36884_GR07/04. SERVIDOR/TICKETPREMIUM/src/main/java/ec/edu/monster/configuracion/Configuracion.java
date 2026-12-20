package ec.edu.monster.configuracion;
import java.nio.file.*;import java.util.*;import java.io.*;
public final class Configuracion {
 private static final Properties p=new Properties();
 static{String explicit=System.getProperty("TICKETPREMIUM_ENV_FILE",System.getenv("TICKETPREMIUM_ENV_FILE"));List<Path> paths=new ArrayList<>();if(explicit!=null)paths.add(Path.of(explicit));paths.add(Path.of(".env"));paths.add(Path.of("04. SERVIDOR","TICKETPREMIUM",".env"));for(Path f:paths)if(Files.isRegularFile(f)){try(var r=Files.newBufferedReader(f)){p.load(r);}catch(IOException e){throw new IllegalStateException("No se pudo leer la configuración",e);}break;}}
 public static String get(String k,String d){return System.getProperty(k,System.getenv().getOrDefault(k,p.getProperty(k,d)));}
 private Configuracion(){}
}

